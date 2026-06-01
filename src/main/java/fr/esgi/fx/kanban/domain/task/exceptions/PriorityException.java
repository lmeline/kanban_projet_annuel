package fr.esgi.fx.kanban.domain.task.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.task.valueobjects.Priority} value object.
 */
public class PriorityException extends RuntimeException {

    protected PriorityException(String message) { super(message); }

    public static final class Empty extends PriorityException {
        public Empty() {
            super("La priorité ne peut pas être vide");
        }
    }

    public static final class Invalid extends PriorityException {
        public Invalid(String value) {
            super("Priorité inconnue : '" + value + "' (attendu : LOW, MEDIUM, HIGH)");
        }
    }
}
