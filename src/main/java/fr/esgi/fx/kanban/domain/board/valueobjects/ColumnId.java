package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Column} entity.
 * Scoped to a single board through the persistence layer.
 */
public record ColumnId(Long value) {

    public ColumnId {
        if (value == null || value.equals(0L)) {
            throw new IdentifierException.NullValue();
        }
    }

    /**
     * Factory method for callers that hold the raw persistence value.
     */
    public static ColumnId fromLong(Long value) { return new ColumnId(value); }
}
