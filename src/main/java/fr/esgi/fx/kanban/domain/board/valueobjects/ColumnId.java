package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Column} entity.
 * Scoped to a single board through the persistence layer.
 */
public record ColumnId(UUID value) {
    public ColumnId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static ColumnId fromUuid(UUID value) { return new ColumnId(value); }
    public static ColumnId fromString(String value) { return new ColumnId(Identifiers.parseString(value)); }
    public static ColumnId generate() { return new ColumnId(Identifiers.generate()); }
    @Override
    public String toString() { return value.toString(); }
}
