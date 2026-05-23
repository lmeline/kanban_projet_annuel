package fr.esgi.fx.kanban.application.board.readmodels;

import java.util.List;

/**
 * Full projection of a board for the kanban detail view.
 * Carries everything needed to render the board page: meta, columns, task types
 * and members. Sub-collections are themselves projections, not domain entities.
 */
public record BoardReadModel(
        String id,
        String title,
        String color,
        String lastActivityAt,
        String lastModifiedAt,
        List<ColumnReadModel> columns,
        List<TaskTypeReadModel> taskTypes,
        List<BoardMemberReadModel> members
) { }
