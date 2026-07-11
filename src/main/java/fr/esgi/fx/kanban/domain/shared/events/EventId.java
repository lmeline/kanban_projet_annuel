package fr.esgi.fx.kanban.domain.shared.events;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link DomainEvent}.
 * Generated at event emission so the same identity travels from the aggregate
 * to the outbox to any downstream listener.
 */
public record EventId(UUID value) {
    public EventId {
        if (value == null) throw new IdentifierException.NullValue();
    }

    public static EventId fromUuid(UUID value) { return new EventId(value); }
    public static EventId fromString(String value) { return new EventId(Identifiers.parseString(value)); }
    public static EventId generate() { return new EventId(Identifiers.generate()); }

    @Override
    public String toString() { return value.toString(); }
}
