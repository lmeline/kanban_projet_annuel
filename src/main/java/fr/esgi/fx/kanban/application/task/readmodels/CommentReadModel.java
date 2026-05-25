package fr.esgi.fx.kanban.application.task.readmodels;

public record CommentReadModel(
        String commentId,
        String taskId,
        String authorId,
        String authorUsername,
        String authorEmail,
        String content,
        String lastModifiedAt
) {
}
