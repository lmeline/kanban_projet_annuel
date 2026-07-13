package fr.esgi.fx.kanban.application.task.readmodels;

/**
 * Projection of a task for the board kanban grid.
 * Lightweight on purpose: only the data needed to render a task card
 * (title, priority, type, column, assignee, comments count, dates).
 * Description, comments and attachments are excluded and fetched via
 * {@link TaskReadModel} when the user opens a task.
 */
public record TaskSummary(
        String id,
        String title,
        String priority,
        String taskTypeId,
        String columnId,
        Double position,
        Integer commentsCount,
        String assigneeId,
        String lastActivityAt,
        String boardId
) {}
