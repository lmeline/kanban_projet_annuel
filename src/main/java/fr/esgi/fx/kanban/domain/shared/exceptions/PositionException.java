package fr.esgi.fx.kanban.domain.shared.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.task.valueobjects.Position} value object.
 */
public class PositionException extends RuntimeException {

    private PositionException(String message) { super(message); }

    public static class Invalid extends PositionException {
        public Invalid() {
            super("Une position doit être un nombre fini (NaN et infini interdits)");
        }
    }
}
