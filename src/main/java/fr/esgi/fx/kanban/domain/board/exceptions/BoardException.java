package fr.esgi.fx.kanban.domain.board.exceptions;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

/**
 * Base class for all domain exceptions raised by the Board aggregate.
 * Each specific failure mode is declared as a sealed-style nested final subclass
 * so callers can react with pattern matching on the exact case.
 */
public class BoardException extends RuntimeException {

    protected BoardException(String message) { super(message); }

    /**
     * Thrown when a Board cannot be loaded from persistence.
     */
    public static final class NotFound extends BoardException {
        public NotFound(BoardId id) {
            super("Board introuvable : " + id.value());
        }
    }
}
