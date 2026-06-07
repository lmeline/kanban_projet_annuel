package fr.esgi.fx.kanban.domain.shared.events;

/**
 * Marker interface for domain events.
 * Implementations are immutable records carrying the data needed to react to
 * a state change inside an aggregate. Each event carries its own identity so
 * it can be traced from emission through the outbox to any downstream listener.
 */
public interface DomainEvent {
    EventId id();
}
