package fr.esgi.fx.kanban.application.board.readmodels;

/**
 * Projection of a task type inside a {@link BoardReadModel}.
 * Carries identity, label and color used to tag tasks of the board.
 */
public record TaskTypeReadModel(
        String id,
        String label,
        String color
) { }
