const GATEWAY_URL =
    process.env.API_GATEWAY_URL || 'http://localhost:8090';

const normalize = value =>
    String(value ?? '').trim().toLowerCase();

function error(message, status) {
    return Object.assign(new Error(message), { status });
}

async function getProfile(id, authorization) {

    let response;

    try {

        response = await fetch(
            `${GATEWAY_URL}/api/profiles/${encodeURIComponent(id)}`,
            {
                headers: {
                    Authorization: authorization
                },
                signal: AbortSignal.timeout(5000)
            }
        );

    } catch (err) {

        throw error('Service Profile indisponible', 503);
    }

    if (!response.ok) {

        const status = [401, 403, 404].includes(response.status)
            ? response.status
            : 502;

        throw error(
            `Impossible de recuperer le profil ${id}`,
            status
        );
    }

    return response.json();
}

async function calculateMatching(body, authorization) {

    const { etudiantId, colocataireId } = body;

    if (
        !/^[1-9]\d*$/.test(String(etudiantId)) ||
        !/^[1-9]\d*$/.test(String(colocataireId)) ||
        String(etudiantId) === String(colocataireId)
    ) {
        throw error('Identifiants des etudiants invalides', 400);
    }

    const [p1, p2] = await Promise.all([
        getProfile(etudiantId, authorization),
        getProfile(colocataireId, authorization)
    ]);

    const h1 = p1.housingPreference || {};
    const h2 = p2.housingPreference || {};

    const l1 = p1.lifestylePreference || {};
    const l2 = p2.lifestylePreference || {};

    const criteres = [];

    function add(nom, poids, valeur) {

        criteres.push({
            nom,
            poids,
            valeur: String(valeur)
        });
    }

    function compare(nom, poids, a, b) {

        if (normalize(a) && normalize(b)) {

            add(
                nom,
                poids,
                normalize(a) === normalize(b) ? 100 : 0
            );
        }
    }

    const budgets = [
        h1.budgetMinimum,
        h1.budgetMaximum,
        h2.budgetMinimum,
        h2.budgetMaximum
    ];

    if (budgets.every(v => v != null && Number.isFinite(Number(v)))) {

        const [min1, max1, min2, max2] = budgets.map(Number);

        if (min1 <= max1 && min2 <= max2) {

            const compatible =
                Math.max(min1, min2) <= Math.min(max1, max2);

            add('Budget', 25, compatible ? 100 : 0);
        }
    }

    compare('Ville', 15, h1.villePreferee, h2.villePreferee);

    compare('Type logement', 10, h1.typeLogement, h2.typeLogement);

    compare('Ambiance', 15, l1.ambiance, l2.ambiance);

    compare('Transport', 10, l1.transport, l2.transport);

    compare('Habitudes', 15, l1.habitudes, l2.habitudes);

    compare(
        'Colocation',
        10,
        l1.preferencesColocation,
        l2.preferencesColocation
    );

    const totalPoids = criteres.reduce(
        (sum, c) => sum + c.poids,
        0
    );

    const totalScore = criteres.reduce(
        (sum, c) => sum + c.poids * Number(c.valeur),
        0
    );

    const score = totalPoids === 0
        ? 0
        : Math.round(totalScore / totalPoids);

    return {

        etudiantId: String(etudiantId),

        colocataireId: String(colocataireId),

        scoreCompatibilite: score,

        scoreGlobal: score,

        criteres
    };
}

module.exports = { calculateMatching };