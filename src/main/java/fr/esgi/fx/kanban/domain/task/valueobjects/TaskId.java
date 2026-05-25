package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a Task aggregate.
 */
public record TaskId(UUID value) {
    public TaskId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static TaskId fromUuid(UUID value) { return new TaskId(value); }
    public static TaskId fromString(String value) { return new TaskId(Identifiers.parseString(value)); }
    public static TaskId generate() { return new TaskId(Identifiers.generate()); }

    @Override
    public String toString() { return value.toString(); }
}
