package fr.esgi.fx.kanban.application.task.readmodels;

/**
 * Projection of a task assigned to the connected user, shaped for the dashboard.
 * Unlike {@link TaskSummary} (board kanban grid), this projection carries display
 * labels resolved server-side — board name, task type (name + color) and column
 * (name + color): on the dashboard, tasks span several boards, so these cannot be
 * resolved from a single board already loaded client-side.
 * Column position is excluded: there is no kanban grid to place the card in.
 */
public record AssignedTaskSummary(
        String id,
        String title,
        String priority,
        Integer commentsCount,
        String lastActivityAt,
        String boardId,
        String boardName,
        String taskTypeName,
        String taskTypeColor,
        String columnName,
        String columnColor
) {}
