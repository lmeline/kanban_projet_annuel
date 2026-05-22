package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Column} entity.
 * Scoped to a single board through the persistence layer.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record ColumnId(Identifier value) {
    public static ColumnId fromString(String value) { return new ColumnId(Identifier.fromString(value)); }
    public static ColumnId fromLong(Long value)     { return new ColumnId(Identifier.fromLong(value));   }
    public static ColumnId generate()                { return new ColumnId(Identifier.generate());        }
    public long toLong()                             { return value.toLong();                             }
    @Override public String toString()               { return value.toString();                           }
}
