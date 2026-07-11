package fr.esgi.fx.kanban.infrastructure.shared.scheduled;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Base class for any background task that runs on a fixed delay.
 * Centralises thread creation (daemon, named), scheduling and uncaught-exception
 * safety so subclasses only declare their work and their cadence.
 *
 * <p>Subclasses override {@link #run()} with the actual business logic. The
 * runtime never lets a {@link RuntimeException} escape the scheduler tick — that
 * would silently kill the periodic invocation. Errors are logged via
 * {@link Throwable#printStackTrace()} and the next tick still fires.</p>
 */
public abstract class ScheduledTask {

    private final String name;
    private final long intervalSeconds;
    private final ScheduledExecutorService scheduler;

    protected ScheduledTask(String name, long intervalSeconds) {
        this.name = name;
        this.intervalSeconds = intervalSeconds;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, name);
            t.setDaemon(true);
            return t;
        });
    }

    public final void start() {
        scheduler.scheduleWithFixedDelay(this::runSafe, 0, intervalSeconds, TimeUnit.SECONDS);
        System.out.println("✅ " + name + " started (every " + intervalSeconds + "s)");
    }

    public final void stop() {
        scheduler.shutdownNow();
    }

    /** Concrete tasks describe the actual work performed at each tick. */
    protected abstract void run();

    private void runSafe() {
        try {
            run();
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }
}
