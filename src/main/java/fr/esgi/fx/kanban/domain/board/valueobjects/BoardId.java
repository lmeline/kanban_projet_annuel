package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Board} aggregate.
 */
public record BoardId(UUID value) {
    public BoardId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static BoardId fromUuid(UUID value) { return new BoardId(value); }
    public static BoardId fromString(String value) { return new BoardId(Identifiers.parseString(value)); }
    public static BoardId generate() { return new BoardId(Identifiers.generate()); }
    @Override
    public String toString() { return value.toString(); }
}
