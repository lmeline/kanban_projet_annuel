package fr.esgi.fx.kanban.application.task.readmodels;

/**
 * Projection of a task assigned to the connected user, shaped for the dashboard.
 * Unlike {@link TaskSummary} (board kanban grid), this projection carries the
 * board name and the task type name: on the dashboard, tasks span several boards,
 * so their labels cannot be resolved from a single board already loaded client-side.
 * Column and position are excluded: there is no kanban grid to place the card in.
 */
public record AssignedTaskSummary(
        String id,
        String title,
        String priority,
        Integer commentsCount,
        String lastActivityAt,
        String boardId,
        String boardName,
        String taskTypeName
) {}
