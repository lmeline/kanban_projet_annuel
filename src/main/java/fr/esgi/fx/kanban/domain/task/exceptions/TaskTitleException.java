package fr.esgi.fx.kanban.domain.task.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle} value object.
 */
public class TaskTitleException extends RuntimeException {

    protected TaskTitleException(String message) { super(message); }

    public static final class Empty extends TaskTitleException {
        public Empty() {
            super("Le titre de la tâche ne peut pas être vide");
        }
    }

    public static final class TooLong extends TaskTitleException {
        public TooLong(int limit) {
            super("Le titre de la tâche ne doit pas dépasser " + limit + " caractères");
        }
    }
}
