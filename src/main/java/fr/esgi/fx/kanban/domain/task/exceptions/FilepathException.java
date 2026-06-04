package fr.esgi.fx.kanban.domain.task.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.task.valueobjects.Filepath} value object.
 */
public class FilepathException extends RuntimeException {

    protected FilepathException(String message) { super(message); }

    public static final class Empty extends FilepathException {
        public Empty() {
            super("Le chemin de stockage ne peut pas être vide");
        }
    }
}
