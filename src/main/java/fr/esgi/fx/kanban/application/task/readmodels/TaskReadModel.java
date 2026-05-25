package fr.esgi.fx.kanban.application.task.readmodels;

import java.util.List;

public record TaskReadModel(
        String taskId,
        String title,
        String priority,
        String taskTypeId,
        String assigneeId,
        String columnId,
        String content,
        List<String> attachments,
        List<CommentReadModel> comments,
        String boardId,
        String lastModifiedAt,
        String lastActivityAt
) {}
