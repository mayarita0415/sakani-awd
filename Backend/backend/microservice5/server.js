require('dotenv').config();

const express = require('express');
const { Pool } = require('pg');
const { randomUUID } = require('crypto');
const { Eureka } = require('eureka-js-client');
const amqp = require('amqplib');

const { authenticate, authorize } = require('./security');

const { calculateMatching } = require('./matchingScore');

const {
    initAcceptedApplications,
    registerAcceptedConsumer
} = require('./applicationAccepted');

const app = express();

app.use(express.json());

// ======================================================
// SECURITE KEYCLOAK
// ======================================================

app.use(
    '/api/matchings',
    authenticate,
    authorize('matchings', matchById)
);

app.use(
    '/api/recommendations',
    authenticate,
    authorize('recommendations', recommendationById)
);

// ======================================================
// POSTGRESQL
// ======================================================

const port = Number(process.env.PORT || 8085);

const pool = new Pool({

    host: process.env.PGHOST || 'localhost',

    port: Number(process.env.PGPORT || 5432),

    user: process.env.PGUSER || 'postgres',

    password: process.env.PGPASSWORD || '',

    database: process.env.PGDATABASE || 'matching_db',

    max: 10
});

// ======================================================
// RABBITMQ
// ======================================================

async function startRabbitConsumer() {

    const rabbitUrl =
        process.env.RABBITMQ_URL || 'amqp://localhost:5672';

    const connection = await amqp.connect(rabbitUrl);

    const channel = await connection.createChannel();

    const queue = 'visit.booked.queue';

    await channel.assertQueue(queue, {
        durable: true
    });

    await channel.prefetch(1);

    // Consumer ApplicationAccepted provenant de MS3
    await registerAcceptedConsumer(channel, pool);

    console.log('==================================');

    console.log('MS5 CONNECTE A RABBITMQ');

    console.log('En attente des evenements VisitBooked...');

    console.log('==================================');

    // Consumer VisitBooked provenant de MS4
    await channel.consume(queue, msg => {

        if (!msg) return;

        try {

            const event = JSON.parse(msg.content.toString());

            console.log('==================================');

            console.log('EVENEMENT VISITBOOKED RECU PAR MS5');

            console.log('Booking ID :', event.bookingId);

            console.log('Student ID :', event.studentId);

            console.log('Housing ID :', event.housingId);

            console.log('Owner ID :', event.ownerId);

            console.log('Start Time :', event.startTime);

            console.log('End Time :', event.endTime);

            console.log('Evenement complet :', event);

            console.log('==================================');

            channel.ack(msg);

            console.log('MESSAGE CONFIRME PAR MS5 (ACK)');

        } catch (error) {

            console.error(
                'Erreur lors du traitement de VisitBooked :',
                error
            );

            channel.nack(msg, false, false);
        }
    });

    connection.on('error', error => {

        console.error(
            'Erreur connexion RabbitMQ :',
            error.message
        );
    });

    connection.on('close', () => {

        console.error('Connexion RabbitMQ fermee.');
    });

    return { connection, channel };
}

// ======================================================
// UTILITAIRES
// ======================================================

const fail = (message, status = 404) =>
    Object.assign(new Error(message), { status });

const run = handler => async (req, res, next) => {

    try {

        await handler(req, res);

    } catch (err) {

        next(err);
    }
};

const dateNow = () => new Date().toISOString();

// ======================================================
// INITIALISATION POSTGRESQL
// ======================================================

async function initDb() {

    await pool.query(`
        CREATE TABLE IF NOT EXISTS matchings (
                                                 id VARCHAR(36) PRIMARY KEY,
            "etudiantId" VARCHAR(255) NOT NULL,
            "colocataireId" VARCHAR(255) NOT NULL,
            "scoreCompatibilite" DOUBLE PRECISION,
            "scoreGlobal" DOUBLE PRECISION,
            "dateCalcul" TIMESTAMPTZ
            )
    `);

    await pool.query(`
        CREATE TABLE IF NOT EXISTS criteres_matching (
                                                         id VARCHAR(36) PRIMARY KEY,
            matching_id VARCHAR(36) NOT NULL,
            nom VARCHAR(255),
            poids DOUBLE PRECISION,
            valeur VARCHAR(255),
            FOREIGN KEY (matching_id)
            REFERENCES matchings(id) ON DELETE CASCADE
            )
    `);

    await pool.query(`
        CREATE TABLE IF NOT EXISTS recommendations (
                                                       id VARCHAR(36) PRIMARY KEY,
            "etudiantId" VARCHAR(255) NOT NULL,
            "logementId" BIGINT,
            score DOUBLE PRECISION,
            "dateCreation" TIMESTAMPTZ,
            type VARCHAR(20) NOT NULL
            CHECK (type IN ('LOGEMENT', 'COLOCATAIRE'))
            )
    `);
}

// ======================================================
// MATCHINGS
// ======================================================

const mappingMatch = m => ({

    id: m.id,

    etudiantId: m.etudiantId,

    colocataireId: m.colocataireId,

    scoreCompatibilite:
        m.scoreCompatibilite ?? 0,

    scoreGlobal:
        m.scoreGlobal ?? m.scoreCompatibilite ?? 0,

    dateCalcul:
        m.dateCalcul || dateNow(),

    criteres:
        Array.isArray(m.criteres) ? m.criteres : []
});

async function matchById(id) {

    const { rows } = await pool.query(

        'SELECT * FROM matchings WHERE id=$1',

        [id]
    );

    if (!rows.length) {

        throw fail('Matching introuvable');
    }

    const { rows: criteria } = await pool.query(`

        SELECT id, nom, poids, valeur

        FROM criteres_matching

        WHERE matching_id=$1

    `, [id]);

    return {

        ...rows[0],

        criteres: criteria
    };
}

async function matchesWhere(where = '', args = []) {

    const { rows } = await pool.query(

        'SELECT id FROM matchings ' + where,

        args
    );

    return Promise.all(

        rows.map(row => matchById(row.id))
    );
}

async function saveMatch(id, body, isUpdate = false) {

    if (!body.etudiantId || !body.colocataireId) {

        throw fail(
            'etudiantId et colocataireId obligatoires',
            400
        );
    }

    const m = mappingMatch({ ...body, id });

    const conn = await pool.connect();

    try {

        await conn.query('BEGIN');

        if (isUpdate) {

            await conn.query(`
                UPDATE matchings
                SET "etudiantId"=$1,
                    "colocataireId"=$2,
                    "scoreCompatibilite"=$3,
                    "scoreGlobal"=$4,
                    "dateCalcul"=$5
                WHERE id=$6
            `, [
                m.etudiantId,
                m.colocataireId,
                m.scoreCompatibilite,
                m.scoreGlobal,
                m.dateCalcul,
                id
            ]);

            await conn.query(

                'DELETE FROM criteres_matching WHERE matching_id=$1',

                [id]
            );

        } else {

            await conn.query(`
                INSERT INTO matchings (
                    id,
                    "etudiantId",
                    "colocataireId",
                    "scoreCompatibilite",
                    "scoreGlobal",
                    "dateCalcul"
                )
                VALUES ($1,$2,$3,$4,$5,$6)
            `, [
                id,
                m.etudiantId,
                m.colocataireId,
                m.scoreCompatibilite,
                m.scoreGlobal,
                m.dateCalcul
            ]);
        }

        for (const c of m.criteres) {

            await conn.query(`
                INSERT INTO criteres_matching (
                    id,
                    matching_id,
                    nom,
                    poids,
                    valeur
                )
                VALUES ($1,$2,$3,$4,$5)
            `, [
                randomUUID(),
                id,
                c.nom ?? null,
                c.poids ?? null,
                c.valeur ?? null
            ]);
        }

        await conn.query('COMMIT');

    } catch (error) {

        await conn.query('ROLLBACK');

        throw error;

    } finally {

        conn.release();
    }

    return matchById(id);
}

// Afficher tous les matchings

app.get('/api/matchings',

    run(async (_req, res) => {

        res.json(await matchesWhere());
    })
);

// Matchings par etudiant

app.get('/api/matchings/etudiant/:etudiantId',

    run(async (req, res) => {

        res.json(await matchesWhere(
            'WHERE "etudiantId"=$1 ORDER BY "scoreGlobal" DESC',
            [req.params.etudiantId]
        ));
    })
);

// Colocataires compatibles

app.get('/api/matchings/compatibles/:etudiantId',

    run(async (req, res) => {

        res.json(await matchesWhere(
            'WHERE "etudiantId"=$1 ORDER BY "scoreGlobal" DESC',
            [req.params.etudiantId]
        ));
    })
);

// Score entre deux etudiants

app.get('/api/matchings/compatibilite/:id1/:id2',

    run(async (req, res) => {

        const { rows } = await pool.query(`
            SELECT "scoreCompatibilite"
            FROM matchings
            WHERE
                ("etudiantId"=$1 AND "colocataireId"=$2)
               OR
                ("etudiantId"=$3 AND "colocataireId"=$4)
                LIMIT 1
        `, [
            req.params.id1,
            req.params.id2,
            req.params.id2,
            req.params.id1
        ]);

        if (!rows.length) {

            throw fail(
                'Aucun matching enregistre pour ces deux etudiants'
            );
        }

        res.json(rows[0].scoreCompatibilite);
    })
);

// Matching par ID

app.get('/api/matchings/:id',

    run(async (req, res) => {

        res.json(await matchById(req.params.id));
    })
);

// Creation avec calcul automatique

app.post('/api/matchings',

    run(async (req, res) => {

        const data = await calculateMatching(

            req.body,

            req.headers.authorization
        );

        const matching = await saveMatch(

            randomUUID(),

            data
        );

        res.status(201).json(matching);
    })
);

// Modification avec recalcul automatique

app.put('/api/matchings/:id',

    run(async (req, res) => {

        await matchById(req.params.id);

        const data = await calculateMatching(

            req.body,

            req.headers.authorization
        );

        res.json(await saveMatch(

            req.params.id,

            data,

            true
        ));
    })
);

// Suppression

app.delete('/api/matchings/:id',

    run(async (req, res) => {

        await matchById(req.params.id);

        await pool.query(

            'DELETE FROM matchings WHERE id=$1',

            [req.params.id]
        );

        res.status(204).send();
    })
);

// ======================================================
// RECOMMENDATIONS
// ======================================================

const mapRecommendation = r => ({

    id: r.id,

    etudiantId: r.etudiantId,

    logementId: r.logementId,

    score: r.score ?? 0,

    dateCreation: r.dateCreation || dateNow(),

    type: r.type
});

async function recommendations(where = '', args = []) {

    const { rows } = await pool.query(

        'SELECT * FROM recommendations ' + where,

        args
    );

    return rows.map(r => ({

        ...r,

        logementId:

            r.logementId !== null &&
            Number.isSafeInteger(Number(r.logementId))

                ? Number(r.logementId)

                : r.logementId
    }));
}

async function recommendationById(id) {

    const rows = await recommendations(

        'WHERE id=$1',

        [id]
    );

    if (!rows.length) {

        throw fail('Recommendation introuvable');
    }

    return rows[0];
}

function validateRecommendation(r) {

    if (

        !r.etudiantId ||

        !['LOGEMENT', 'COLOCATAIRE'].includes(r.type)

    ) {

        throw fail(
            'etudiantId et type obligatoires',
            400
        );
    }
}

// Toutes les recommandations

app.get('/api/recommendations',

    run(async (_req, res) => {

        res.json(await recommendations());
    })
);

// Recommandations de logements

app.get('/api/recommendations/etudiant/:etudiantId/logements',

    run(async (req, res) => {

        res.json(await recommendations(

            'WHERE "etudiantId"=$1 AND type=$2 ORDER BY score DESC',

            [req.params.etudiantId, 'LOGEMENT']
        ));
    })
);

// Recommandations de colocataires

app.get('/api/recommendations/etudiant/:etudiantId/colocataires',

    run(async (req, res) => {

        res.json(await recommendations(

            'WHERE "etudiantId"=$1 AND type=$2 ORDER BY score DESC',

            [req.params.etudiantId, 'COLOCATAIRE']
        ));
    })
);

// Actualiser la liste des recommandations

app.post('/api/recommendations/etudiant/:etudiantId/actualiser',

    run(async (req, res) => {

        res.json(await recommendations(

            'WHERE "etudiantId"=$1 ORDER BY score DESC',

            [req.params.etudiantId]
        ));
    })
);

// Recommandations par etudiant

app.get('/api/recommendations/etudiant/:etudiantId',

    run(async (req, res) => {

        res.json(await recommendations(

            'WHERE "etudiantId"=$1',

            [req.params.etudiantId]
        ));
    })
);

// Recommandations par type

app.get('/api/recommendations/type/:type',

    run(async (req, res) => {

        if (!['LOGEMENT', 'COLOCATAIRE']
            .includes(req.params.type)) {

            throw fail('Type incorrect', 400);
        }

        res.json(await recommendations(

            'WHERE type=$1',

            [req.params.type]
        ));
    })
);

// Recommandation par ID

app.get('/api/recommendations/:id',

    run(async (req, res) => {

        res.json(
            await recommendationById(req.params.id)
        );
    })
);

// Creation d'une recommandation

app.post('/api/recommendations',

    run(async (req, res) => {

        validateRecommendation(req.body);

        const r = mapRecommendation({

            ...req.body,

            id: randomUUID()
        });

        await pool.query(`
            INSERT INTO recommendations (
                id,
                "etudiantId",
                "logementId",
                score,
                "dateCreation",
                type
            )
            VALUES ($1,$2,$3,$4,$5,$6)
        `, [
            r.id,
            r.etudiantId,
            r.logementId ?? null,
            r.score,
            r.dateCreation,
            r.type
        ]);

        res.status(201).json(

            await recommendationById(r.id)
        );
    })
);

// Modification

app.put('/api/recommendations/:id',

    run(async (req, res) => {

        await recommendationById(req.params.id);

        validateRecommendation(req.body);

        const r = mapRecommendation(req.body);

        await pool.query(`
            UPDATE recommendations
            SET "etudiantId"=$1,
                "logementId"=$2,
                score=$3,
                type=$4
            WHERE id=$5
        `, [
            r.etudiantId,
            r.logementId ?? null,
            r.score,
            r.type,
            req.params.id
        ]);

        res.json(

            await recommendationById(req.params.id)
        );
    })
);

// Suppression

app.delete('/api/recommendations/:id',

    run(async (req, res) => {

        await recommendationById(req.params.id);

        await pool.query(

            'DELETE FROM recommendations WHERE id=$1',

            [req.params.id]
        );

        res.status(204).send();
    })
);

// ======================================================
// SWAGGER / OPENAPI
// ======================================================

const paths = {};

function api(path, methods, tag) {

    paths[path] = {};

    for (const method of methods) {

        const parameters = [

            ...path.matchAll(/\{(\w+)\}/g)

        ].map(m => ({

            name: m[1],

            in: 'path',

            required: true,

            schema: { type: 'string' }
        }));

        const actualiser =
            path.endsWith('/actualiser');

        const hasBody =
            method === 'put' ||
            (method === 'post' && !actualiser);

        paths[path][method] = {

            tags: [tag],

            summary: `${method.toUpperCase()} ${path}`,

            parameters,

            ...(hasBody ? {

                requestBody: {

                    required: true,

                    content: {

                        'application/json': {

                            schema: {

                                $ref: tag === 'Matchings'

                                    ? '#/components/schemas/MatchingRequest'

                                    : '#/components/schemas/Recommendation'
                            }
                        }
                    }
                }

            } : {}),

            responses: {

                [method === 'post' && !actualiser

                    ? '201'

                    : method === 'delete'

                        ? '204'

                        : '200']:

                    { description: 'OK' },

                '400': {
                    description: 'Invalid request'
                },

                '401': {
                    description: 'Unauthorized'
                },

                '403': {
                    description: 'Forbidden'
                },

                '404': {
                    description: 'Not found'
                }
            }
        };
    }
}

// Documentation Matchings

api(
    '/api/matchings',
    ['get', 'post'],
    'Matchings'
);

api(
    '/api/matchings/{id}',
    ['get', 'put', 'delete'],
    'Matchings'
);

api(
    '/api/matchings/etudiant/{etudiantId}',
    ['get'],
    'Matchings'
);

api(
    '/api/matchings/compatibles/{etudiantId}',
    ['get'],
    'Matchings'
);

api(
    '/api/matchings/compatibilite/{id1}/{id2}',
    ['get'],
    'Matchings'
);

// Documentation Recommendations

api(
    '/api/recommendations',
    ['get', 'post'],
    'Recommendations'
);

api(
    '/api/recommendations/{id}',
    ['get', 'put', 'delete'],
    'Recommendations'
);

api(
    '/api/recommendations/etudiant/{etudiantId}',
    ['get'],
    'Recommendations'
);

api(
    '/api/recommendations/type/{type}',
    ['get'],
    'Recommendations'
);

api(
    '/api/recommendations/etudiant/{etudiantId}/logements',
    ['get'],
    'Recommendations'
);

api(
    '/api/recommendations/etudiant/{etudiantId}/colocataires',
    ['get'],
    'Recommendations'
);

api(
    '/api/recommendations/etudiant/{etudiantId}/actualiser',
    ['post'],
    'Recommendations'
);

// Configuration Swagger

const openapi = {

    openapi: '3.0.3',

    info: {

        title: 'Sakani MS5 - Matching et Recommandations (Node.js)',

        version: '1.0.0'
    },

    servers: [
        { url: '/' }
    ],

    security: [
        { bearerAuth: [] }
    ],

    tags: [

        { name: 'Matchings' },

        { name: 'Recommendations' }
    ],

    paths,

    components: {

        securitySchemes: {

            bearerAuth: {

                type: 'http',

                scheme: 'bearer',

                bearerFormat: 'JWT'
            }
        },

        schemas: {

            MatchingRequest: {

                type: 'object',

                required: [
                    'etudiantId',
                    'colocataireId'
                ],

                properties: {

                    etudiantId: {
                        type: 'string'
                    },

                    colocataireId: {
                        type: 'string'
                    }
                }
            },

            Matching: {

                type: 'object',

                properties: {

                    id: {
                        type: 'string'
                    },

                    etudiantId: {
                        type: 'string'
                    },

                    colocataireId: {
                        type: 'string'
                    },

                    scoreCompatibilite: {
                        type: 'number'
                    },

                    scoreGlobal: {
                        type: 'number'
                    },

                    dateCalcul: {
                        type: 'string',
                        format: 'date-time'
                    },

                    criteres: {

                        type: 'array',

                        items: {

                            type: 'object',

                            properties: {

                                nom: {
                                    type: 'string'
                                },

                                poids: {
                                    type: 'number'
                                },

                                valeur: {
                                    type: 'string'
                                }
                            }
                        }
                    }
                }
            },

            Recommendation: {

                type: 'object',

                required: [
                    'etudiantId',
                    'type'
                ],

                properties: {

                    id: {
                        type: 'string'
                    },

                    etudiantId: {
                        type: 'string'
                    },

                    logementId: {
                        type: 'integer'
                    },

                    score: {
                        type: 'number'
                    },

                    dateCreation: {
                        type: 'string',
                        format: 'date-time'
                    },

                    type: {

                        type: 'string',

                        enum: [
                            'LOGEMENT',
                            'COLOCATAIRE'
                        ]
                    }
                }
            }
        }
    }
};

app.get('/v3/api-docs', (_req, res) => {

    res.json(openapi);
});

// ======================================================
// HEALTH CHECK
// ======================================================

app.get('/health',

    run(async (_req, res) => {

        await pool.query('SELECT 1');

        res.json({

            status: 'UP',

            service: 'MICROSERVICE5',

            technology: 'Node.js'
        });
    })
);

// ======================================================
// GLOBAL ERROR HANDLER
// ======================================================

app.use((err, _req, res, _next) => {

    console.error(err);

    res.status(err.status || 500).json({

        message: err.status

            ? err.message

            : 'Erreur interne'
    });
});

// ======================================================
// START APPLICATION + EUREKA + RABBITMQ
// ======================================================

async function start() {

    // Initialisation des tables PostgreSQL

    await initDb();

    await initAcceptedApplications(pool);

    // Demarrage du serveur

    app.listen(port, () => {

        console.log(
            `Microservice 5 Node.js listening on ${port}`
        );
    });

    // Demarrage RabbitMQ

    startRabbitConsumer().catch(error => {

        console.error(
            'Erreur connexion RabbitMQ :',
            error
        );
    });

    // Enregistrement Eureka

    const host =
        process.env.SERVICE_HOST || 'localhost';

    const client = new Eureka({

        instance: {

            app: 'MICROSERVICE5',

            instanceId:
                `${host}:microservice5:${port}`,

            hostName: host,

            ipAddr: '127.0.0.1',

            statusPageUrl:
                `http://${host}:${port}/health`,

            healthCheckUrl:
                `http://${host}:${port}/health`,

            homePageUrl:
                `http://${host}:${port}/`,

            port: {

                $: port,

                '@enabled': true
            },

            vipAddress: 'MICROSERVICE5',

            dataCenterInfo: {

                '@class':
                    'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',

                name: 'MyOwn'
            }
        },

        eureka: {

            host:
                process.env.EUREKA_HOST || 'localhost',

            port:
                Number(process.env.EUREKA_PORT || 8761),

            servicePath: '/eureka/apps/',

            maxRetries: 5
        }
    });

    client.start(error => {

        if (error) {

            console.error(
                'Eureka registration failed:',
                error.message
            );

        } else {

            console.log(
                'Registered MICROSERVICE5 in Eureka'
            );
        }
    });

    process.on('SIGINT', () => {

        client.stop(() => process.exit(0));
    });
}

start().catch(error => {

    console.error(
        'MS5 startup failed:',
        error
    );

    process.exit(1);
});