package fr.esgi.fx.kanban.application.task.readmodels;

public record TaskSummary(
        String id,
        String title,
        String priority,
        String taskTypeId,
        String columnId,
        Integer commentsCount,
        String assigneeId,
        String lastModifiedAt,
        String lastActivityAt
) {}
