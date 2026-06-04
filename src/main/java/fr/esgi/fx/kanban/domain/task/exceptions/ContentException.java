package fr.esgi.fx.kanban.domain.task.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.task.valueobjects.Content} value object.
 */
public class ContentException extends RuntimeException {

    protected ContentException(String message) { super(message); }

    public static final class Empty extends ContentException {
        public Empty() {
            super("Le contenu ne peut pas être vide");
        }
    }
}
