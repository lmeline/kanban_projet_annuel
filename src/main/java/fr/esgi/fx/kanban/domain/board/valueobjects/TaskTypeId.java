package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.TaskType} entity.
 * Scoped to a single board through the persistence layer.
 */
public record TaskTypeId(UUID value) {
    public TaskTypeId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static TaskTypeId fromUuid(UUID value) { return new TaskTypeId(value); }
    public static TaskTypeId fromString(String value) { return new TaskTypeId(Identifiers.parseString(value)); }
    public static TaskTypeId generate() { return new TaskTypeId(Identifiers.generate()); }
    @Override
    public String toString() { return value.toString(); }
}
