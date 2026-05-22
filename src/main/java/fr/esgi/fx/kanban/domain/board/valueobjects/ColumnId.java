package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Column} entity.
 * Scoped to a single board through the persistence layer.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record ColumnId(Identifier value) {

    /**
     * Reconstructs a ColumnId from its persisted Long representation.
     * Null/zero validation is delegated to {@link Identifier}.
     */
    public static ColumnId fromLong(Long value) {
        return new ColumnId(Identifier.fromLong(value));
    }

    /**
     * Factory Method to generate a brand new ColumnId.
     */
    public static ColumnId generate() {
        return new ColumnId(Identifier.generate());
    }

    /**
     * Convenience shortcut to extract the raw numerical value.
     */
    public long toLong() {
        return value.toLong();
    }
}
