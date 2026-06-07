package fr.esgi.fx.kanban.infrastructure.shared.outbox;

import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.scheduled.ScheduledTask;

import java.util.List;
import java.util.UUID;

/**
 * Background poller for the outbox table.
 * Periodically fetches a batch of unprocessed events, dispatches each to its
 * listener, and marks the row processed on success or increments the attempt
 * counter on failure. After {@link #MAX_ATTEMPTS} failures an entry is left as
 * a dead-letter (no further retry).
 *
 * <p>Events freshly written are deliberately ignored for {@link #DELAY_SECONDS}
 * seconds so a burst of rapid mutations (e.g. assignment toggled three times
 * within a few seconds) has time to settle before any of them is delivered.</p>
 */
public final class ScheduledOutboxWorker extends ScheduledTask {

    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 5;
    private static final long POLL_SECONDS = 30;
    private static final long DELAY_SECONDS = 60;

    private final JdbcTemplate database;
    private final OutboxDispatcher dispatcher;

    public ScheduledOutboxWorker(JdbcTemplate database, OutboxDispatcher dispatcher) {
        super("outbox-worker", POLL_SECONDS);
        this.database = database;
        this.dispatcher = dispatcher;
    }

    @Override
    protected void run() {
        List<OutboxRow> batch = database.queryMany(
                """
                SELECT id, type, payload FROM outbox_events
                WHERE processed_at IS NULL
                  AND attempts < ?
                  AND occurred_at <= DATEADD(SECOND, -?, CURRENT_TIMESTAMP)
                ORDER BY occurred_at
                LIMIT ?
                """,
                rs -> new OutboxRow(
                        (UUID) rs.getObject("id"),
                        rs.getString("type"),
                        rs.getString("payload")
                ),
                MAX_ATTEMPTS, DELAY_SECONDS, BATCH_SIZE
        );

        for (OutboxRow row : batch) processOne(row);
    }

    private void processOne(OutboxRow row) {
        try {
            dispatcher.dispatch(row);
            database.update(
                    "UPDATE outbox_events SET processed_at = CURRENT_TIMESTAMP WHERE id = ?",
                    row.id()
            );
        } catch (Exception e) {
            String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            if (message.length() > 1024) message = message.substring(0, 1024);
            database.update(
                    "UPDATE outbox_events SET attempts = attempts + 1, last_error = ? WHERE id = ?",
                    message, row.id()
            );
        }
    }
}
