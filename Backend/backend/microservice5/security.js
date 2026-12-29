let JWKS;

async function authenticate(req, res, next) {

    const authorization = req.headers.authorization;

    if (!authorization || !authorization.startsWith('Bearer ')) {
        return res.status(401).json({
            message: 'Token JWT obligatoire'
        });
    }

    try {

        const { jwtVerify, createRemoteJWKSet } = await import('jose');

        const issuer = process.env.KEYCLOAK_ISSUER_URI;
        const audience = process.env.KEYCLOAK_AUDIENCE;

        if (!issuer || !audience) {
            throw new Error('Configuration Keycloak manquante');
        }

        if (!JWKS) {
            JWKS = createRemoteJWKSet(
                new URL(`${issuer}/protocol/openid-connect/certs`)
            );
        }

        const token = authorization.substring(7);

        const { payload } = await jwtVerify(token, JWKS, {
            issuer,
            audience,
            algorithms: ['RS256'],
            requiredClaims: ['exp', 'sub']
        });

        if (payload.typ !== 'Bearer') {
            return res.status(401).json({
                message: 'Access token obligatoire'
            });
        }

        req.user = {
            id: payload.sub,
            profileId: String(payload.profile_id ?? ''),
            roles: payload.realm_access?.roles || []
        };

        next();

    } catch (error) {

        return res.status(401).json({
            message: 'Token invalide ou expire'
        });
    }
}

function authorize(resource, findById) {

    return async (req, res, next) => {

        const { roles, profileId } = req.user;

        if (roles.includes('ADMIN')) {
            return next();
        }

        if (!roles.includes('ETUDIANT') ||
            !/^[1-9]\d*$/.test(profileId)) {

            return res.status(403).json({
                message: 'Acces refuse'
            });
        }

        try {

            const parts = req.path
                .split('/')
                .filter(Boolean)
                .map(decodeURIComponent);

            const method = req.method;

            if (method === 'GET') {

                if (resource === 'matchings') {

                    if (parts.length === 2 &&
                        ['etudiant', 'compatibles'].includes(parts[0]) &&
                        parts[1] === profileId) {

                        return next();
                    }

                    if (parts.length === 3 &&
                        parts[0] === 'compatibilite' &&
                        [parts[1], parts[2]].includes(profileId)) {

                        return next();
                    }
                }

                if (resource === 'recommendations' &&
                    parts[0] === 'etudiant' &&
                    parts[1] === profileId &&
                    (
                        parts.length === 2 ||
                        (parts.length === 3 &&
                            ['logements', 'colocataires'].includes(parts[2]))
                    )) {

                    return next();
                }

                if (parts.length === 1) {

                    const record = await findById(parts[0]);

                    if (String(record.etudiantId) === profileId) {
                        return next();
                    }
                }
            }

            if (method === 'POST' &&
                resource === 'recommendations' &&
                parts.length === 3 &&
                parts[0] === 'etudiant' &&
                parts[1] === profileId &&
                parts[2] === 'actualiser') {

                return next();
            }

            return res.status(403).json({
                message: 'Acces refuse'
            });

        } catch (error) {
            next(error);
        }
    };
}

module.exports = { authenticate, authorize };