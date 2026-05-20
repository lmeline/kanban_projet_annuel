package fr.esgi.fx.kanban.domain.board.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle} value object.
 */
public class BoardTitleException extends RuntimeException {

    protected BoardTitleException(String message) { super(message); }

    /**
     * Thrown when the supplied title is null, empty or blank.
     */
    public static final class Empty extends BoardTitleException {
        public Empty() {
            super("Le titre du board ne peut pas être vide");
        }
    }

    /**
     * Thrown when the supplied title exceeds the maximum allowed length.
     */
    public static final class TooLong extends BoardTitleException {
        public TooLong(int limit) {
            super("Le titre du board ne doit pas dépasser " + limit + " caractères");
        }
    }
}
