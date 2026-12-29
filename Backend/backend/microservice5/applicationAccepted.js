async function initAcceptedApplications(pool) {

    await pool.query(`
        CREATE TABLE IF NOT EXISTS accepted_applications (
            application_id BIGINT PRIMARY KEY,
            student_id BIGINT NOT NULL,
            housing_id BIGINT NOT NULL
        )
    `);
}

async function registerAcceptedConsumer(channel, pool) {

    const exchange = 'application.exchange';

    const queue = 'application.accepted.matching.queue';

    await channel.assertExchange(exchange, 'topic', {
        durable: true
    });

    await channel.assertQueue(queue, {
        durable: true
    });

    await channel.bindQueue(
        queue,
        exchange,
        'application.accepted'
    );

    await channel.consume(queue, async msg => {

        if (!msg) return;

        let event;

        try {

            event = JSON.parse(msg.content.toString());

            const ids = [
                event.applicationId,
                event.studentId,
                event.housingId
            ];

            if (!ids.every(id =>
                Number.isSafeInteger(id) && id > 0)) {

                throw new Error('Identifiants invalides');
            }

        } catch (error) {

            console.error('Evenement invalide', error.message);

            channel.nack(msg, false, false);

            return;
        }

        try {

            await pool.query(`
                INSERT INTO accepted_applications
                    (application_id, student_id, housing_id)
                VALUES ($1, $2, $3)
                ON CONFLICT (application_id) DO NOTHING
            `, [
                event.applicationId,
                event.studentId,
                event.housingId
            ]);

            console.log(
                'MS5 - ApplicationAccepted recu :',
                event.applicationId
            );

            channel.ack(msg);

        } catch (error) {

            console.error(error.message);

            channel.nack(msg, false, true);
        }
    });
}

module.exports = {
    initAcceptedApplications,
    registerAcceptedConsumer
};