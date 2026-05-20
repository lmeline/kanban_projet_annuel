package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.TaskType} entity.
 * Scoped to a single board through the persistence layer.
 */
public record TaskTypeId(Long value) {

    public TaskTypeId {
        if (value == null || value.equals(0L)) {
            throw new IdentifierException.NullValue();
        }
    }

    /**
     * Factory method for callers that hold the raw persistence value.
     */
    public static TaskTypeId fromLong(Long value) { return new TaskTypeId(value); }
}
