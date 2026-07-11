package fr.esgi.fx.kanban.infrastructure.shared.outbox;

import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.scheduled.ScheduledTask;

import java.util.concurrent.TimeUnit;

/**
 * Periodically deletes outbox entries that have been successfully processed and
 * are older than the retention period. Keeps the table bounded without losing
 * recent history that may still be needed for audit or replay. Dead-lettered
 * rows (attempts &gt;= max attempts) are intentionally left in place as durable
 * traces of past incidents.
 */
public final class ScheduledOutboxCleaner extends ScheduledTask {

    private static final int RETENTION_DAYS = 30;

    private final JdbcTemplate database;

    public ScheduledOutboxCleaner(JdbcTemplate database) {
        super("outbox-cleaner", TimeUnit.HOURS.toSeconds(24));
        this.database = database;
    }

    @Override
    protected void run() {
        int deleted = database.update(
                """
                DELETE FROM outbox_events
                WHERE processed_at IS NOT NULL
                  AND processed_at <= DATEADD(DAY, -?, CURRENT_TIMESTAMP)
                """,
                RETENTION_DAYS
        );
        if (deleted > 0) {
            System.out.println("Outbox cleaner: purged " + deleted + " processed entries");
        }
    }
}
