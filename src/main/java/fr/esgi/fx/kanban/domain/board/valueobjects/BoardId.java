package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Board} aggregate.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record BoardId(Identifier value) {

    /**
     * Reconstructs a BoardId from its persisted Long representation.
     * Null/zero validation is delegated to {@link Identifier}.
     */
    public static BoardId fromLong(Long value) {
        return new BoardId(Identifier.fromLong(value));
    }

    /**
     * Factory Method to generate a brand new BoardId.
     */
    public static BoardId generate() {
        return new BoardId(Identifier.generate());
    }

    /**
     * Convenience shortcut to extract the raw numerical value.
     */
    public long toLong() {
        return value.toLong();
    }
}
