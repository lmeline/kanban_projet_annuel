package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.user.User} aggregate.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record UserId(Identifier value) {
    public static UserId fromString(String value) {
        return new UserId(Identifier.fromString(value));
    }
    public static UserId fromLong(Long value) {
        return new UserId(Identifier.fromLong(value));
    }
    public static UserId generate() {
        return new UserId(Identifier.generate());
    }

    public long toLong(){
        return value.toLong();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
