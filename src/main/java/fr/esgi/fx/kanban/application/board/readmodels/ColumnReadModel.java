package fr.esgi.fx.kanban.application.board.readmodels;

/**
 * Projection of a column inside a {@link BoardReadModel}.
 * Carries identity, label, color and the absolute position used for ordering
 * in the SQL view.
 */
public record ColumnReadModel(
        String id,
        String label,
        String color,
        int position
) { }
