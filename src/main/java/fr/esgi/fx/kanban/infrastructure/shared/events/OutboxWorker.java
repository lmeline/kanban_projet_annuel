package fr.esgi.fx.kanban.infrastructure.shared.events;

import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Background poller for the outbox table.
 * Periodically fetches a batch of unprocessed events, dispatches each to its
 * listener, and marks the row processed on success or increments the attempt
 * counter on failure. After {@link #MAX_ATTEMPTS} failures an entry is left as
 * a dead-letter (no further retry).
 */
public final class OutboxWorker {

    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 5;
    private static final long POLL_SECONDS = 30;
    private static final long DELAY_SECONDS = 60;     // grace window letting rapid re-emissions settle

    private final JdbcTemplate database;
    private final OutboxDispatcher dispatcher;
    private final ScheduledExecutorService scheduler;

    public OutboxWorker(JdbcTemplate database, OutboxDispatcher dispatcher) {
        this.database = database;
        this.dispatcher = dispatcher;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "outbox-relay");
            t.setDaemon(true);
            return t;
        });
    }

    public void start() {
        scheduler.scheduleWithFixedDelay(this::pollAndDispatch, 0, POLL_SECONDS, TimeUnit.SECONDS);
        System.out.println("✅ Outbox relay started (polling every " + POLL_SECONDS + "s)");
    }

    public void stop() {
        scheduler.shutdownNow();
    }

    private void pollAndDispatch() {
        try {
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

            for (OutboxRow entry : batch) processOne(entry);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    private void processOne(OutboxRow entry) {
        try {
            dispatcher.dispatch(entry);
            database.update(
                    "UPDATE outbox_events SET processed_at = CURRENT_TIMESTAMP WHERE id = ?",
                    entry.id()
            );
        } catch (Exception e) {
            String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            if (message.length() > 1024) message = message.substring(0, 1024);
            database.update(
                    "UPDATE outbox_events SET attempts = attempts + 1, last_error = ? WHERE id = ?",
                    message, entry.id()
            );
        }
    }
}
