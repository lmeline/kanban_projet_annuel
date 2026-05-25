package fr.esgi.fx.kanban.domain.task.exceptions;

import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

public class TaskException extends RuntimeException {
    protected TaskException(String message) {
        super(message);
    }

    public static class NotFound extends TaskException {
        public NotFound(TaskId taskId) {
            super("La tâche n'a pas été trouvée : " + taskId.toString());
        }
    }
}
