package fr.esgi.fx.kanban.application.task.readmodels;

/**
 * Projection of a comment inside a {@link TaskReadModel}.
 * Exposes author-facing details (username, email) along with the textual content
 * and the modification timestamp.
 */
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
