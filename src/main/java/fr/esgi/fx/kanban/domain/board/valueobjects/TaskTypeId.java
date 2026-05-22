package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.TaskType} entity.
 * Scoped to a single board through the persistence layer.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record TaskTypeId(Identifier value) {

    /**
     * Reconstructs a TaskTypeId from its persisted Long representation.
     * Null/zero validation is delegated to {@link Identifier}.
     */
    public static TaskTypeId fromLong(Long value) {
        return new TaskTypeId(Identifier.fromLong(value));
    }

    /**
     * Factory Method to generate a brand new TaskTypeId.
     */
    public static TaskTypeId generate() {
        return new TaskTypeId(Identifier.generate());
    }

    /**
     * Convenience shortcut to extract the raw numerical value.
     */
    public long toLong() {
        return value.toLong();
    }
}
