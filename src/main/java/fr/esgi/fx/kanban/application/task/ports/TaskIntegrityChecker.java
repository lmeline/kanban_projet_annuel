package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;

/**
 * Cross-aggregate lookup port answering whether the structural references
 * carried by a task command are consistent with the target board.
 *
 * <p>A task cannot reference a column or a task type that belongs to another
 * board — the Task context delegates this check here rather than loading the
 * full Board aggregate just to verify membership of two ids.</p>
 *
 * <p>Implementations live in the infrastructure layer, typically co-located with
 * {@link fr.esgi.fx.kanban.domain.board.ports.BoardRepository} since they share
 * the same persistence access to the {@code columns} and {@code task_types}
 * tables.</p>
 */
public interface TaskIntegrityChecker {

    /**
     * @return {@code true} if both {@code columnId} and {@code taskTypeId} belong
     *         to {@code boardId}, {@code false} otherwise (including when any of
     *         the three entities does not exist).
     */
    boolean hasValidIntegrity(BoardId boardId, ColumnId columnId, TaskTypeId taskTypeId);

    /**
     * Thrown when the underlying persistence lookup fails.
     * Wraps the original cause so it can be inspected upstream.
     */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
