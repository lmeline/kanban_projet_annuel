package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.board.Board} aggregate.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record BoardId(Identifier value) {
    public static BoardId fromString(String value) { return new BoardId(Identifier.fromString(value)); }
    public static BoardId fromLong(Long value)     { return new BoardId(Identifier.fromLong(value));   }
    public static BoardId generate()                { return new BoardId(Identifier.generate());        }
    public long toLong()                            { return value.toLong();                            }
    @Override public String toString()              { return value.toString();                          }
}
