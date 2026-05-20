package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Board} aggregate.
 * Wrapping the raw Long prevents accidental mixups with other identifiers (UserId, ColumnId, ...).
 */
public record BoardId(Long value) {

    public BoardId {
        if (value == null || value.equals(0L)) {
            throw new IdentifierException.NullValue();
        }
    }

    /**
     * Factory method for callers that hold the raw persistence value.
     */
    public static BoardId fromLong(Long value) { return new BoardId(value); }
}
