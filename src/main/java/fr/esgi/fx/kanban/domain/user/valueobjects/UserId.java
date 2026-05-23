package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.user.User} aggregate.
 */
public record UserId(UUID value) {
    public UserId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static UserId fromUuid(UUID value) { return new UserId(value); }
    public static UserId fromString(String value) { return new UserId(Identifiers.parseString(value)); }
    public static UserId generate() { return new UserId(Identifiers.generate()); }
    @Override
    public String toString() { return value.toString(); }
}
