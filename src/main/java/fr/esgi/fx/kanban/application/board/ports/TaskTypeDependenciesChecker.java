package fr.esgi.fx.kanban.application.board.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;

/**
 * Application-layer lookup port answering whether a task type is referenced
 * by any task in the system. Used by command handlers to decide whether a
 * removal is safe before delegating to the aggregate.
 */
public interface TaskTypeDependenciesChecker {

    /**
     * @return {@code true} if at least one task references this task type
     *         (i.e. the task type cannot be safely removed),
     *         {@code false} otherwise.
     */
    boolean hasDependencies(TaskTypeId taskTypeId);
}
