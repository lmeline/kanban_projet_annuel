package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Audit port that records a column transition every time a task moves from one
 * column to another. The feed is purely additive — the recorder never updates
 * or removes anything.
 *
 * <p>This port is intentionally separated from {@link fr.esgi.fx.kanban.domain.task.ports.TaskRepository}:
 * the history is an audit / read-model concern, not a write-side invariant.
 * A null {@code fromColumnId} encodes the very first placement of a task
 * (its creation).</p>
 */
public interface TaskMovementRecorder {

    /**
     * Records a single column transition. Implementations decide their own
     * idempotency strategy (typically: insert a fresh row with a generated id).
     *
     * @param taskId        identity of the task being moved.
     * @param fromColumnId  source column, or {@code null} for the initial placement.
     * @param toColumnId    destination column.
     * @param actorId       identity of the user performing the move.
     */
    void record(TaskId taskId, ColumnId fromColumnId, ColumnId toColumnId, UserId actorId);

    /**
     * Thrown when the underlying persistence write fails.
     * Wraps the original cause so it can be inspected upstream.
     */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
