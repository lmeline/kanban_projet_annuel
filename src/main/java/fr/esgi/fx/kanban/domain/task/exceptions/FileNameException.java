package fr.esgi.fx.kanban.domain.task.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.task.valueobjects.FileName} value object.
 */
public class FileNameException extends RuntimeException {

    protected FileNameException(String message) { super(message); }

    public static final class Empty extends FileNameException {
        public Empty() {
            super("Le nom du fichier ne peut pas être vide");
        }
    }

    public static final class TooLong extends FileNameException {
        public TooLong(int limit) {
            super("Le nom du fichier ne doit pas dépasser " + limit + " caractères");
        }
    }
}
