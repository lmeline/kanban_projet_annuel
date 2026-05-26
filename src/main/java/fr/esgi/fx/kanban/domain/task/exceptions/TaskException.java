package fr.esgi.fx.kanban.domain.task.exceptions;

import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

/**
 * Base class for all domain exceptions raised by the Task aggregate.
 * Each specific failure mode is declared as a sealed-style nested final subclass
 * so callers can react with pattern matching on the exact case.
 */
public class TaskException extends RuntimeException {
    protected TaskException(String message) {
        super(message);
    }

    /**
     * Thrown when a Task cannot be loaded from persistence.
     */
    public static class NotFound extends TaskException {
        public NotFound(TaskId taskId) {
            super("La tâche n'a pas été trouvée : " + taskId.toString());
        }
    }
}
