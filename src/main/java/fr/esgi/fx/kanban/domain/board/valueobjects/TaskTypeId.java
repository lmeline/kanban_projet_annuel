package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.TaskType} entity.
 * Scoped to a single board through the persistence layer.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record TaskTypeId(Identifier value) {
    public static TaskTypeId fromString(String value) { return new TaskTypeId(Identifier.fromString(value)); }
    public static TaskTypeId fromLong(Long value)     { return new TaskTypeId(Identifier.fromLong(value));   }
    public static TaskTypeId generate()                { return new TaskTypeId(Identifier.generate());        }
    public long toLong()                                { return value.toLong();                               }
    @Override public String toString()                  { return value.toString();                             }
}
