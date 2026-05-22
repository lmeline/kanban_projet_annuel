package fr.esgi.fx.kanban.application.board.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;

/**
 * Application-layer lookup port answering whether a task type is referenced
 * by any task on the system. Used by command handlers to decide whether a
 * removal is safe.
 *
 * <p>Owned by the Board context (consumer of the lookup), implemented by the
 * Task context's infrastructure layer.</p>
 */
public interface TaskTypeDependenciesChecker {

    /**
     * @return {@code true} if at least one task references this task type
     *         (i.e. the task type cannot be safely removed),
     *         {@code false} otherwise.
     */
    boolean hasDependencies(TaskTypeId taskTypeId);
}
