package fr.esgi.fx.kanban.application.task.readmodels;

/**
 * Projection of a single column transition inside a {@link TaskReadModel}.
 * Carries the source and destination columns (label + color denormalized),
 * the actor who performed the move, and the moment it happened.
 * A null {@code fromColumnId} marks the initial creation of the task.
 */
public record TaskColumnTransitionReadModel(
        String id,
        String fromColumnId,
        String fromColumnLabel,
        String fromColumnColor,
        String toColumnId,
        String toColumnLabel,
        String toColumnColor,
        String actorId,
        String actorUsername,
        String movedAt
) {}
