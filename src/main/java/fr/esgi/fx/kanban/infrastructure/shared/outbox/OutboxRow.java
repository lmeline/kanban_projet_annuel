package fr.esgi.fx.kanban.infrastructure.shared.outbox;

import java.util.UUID;

/**
 * Row read from {@code outbox_events} pending dispatch.
 * Lightweight representation used by the relay; the actual event is reconstructed
 * by the dispatcher from {@link #payload} based on {@link #type}.
 */
public record OutboxRow(UUID id, String type, String payload, int attempts) {}
