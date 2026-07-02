package fr.esgi.fx.kanban.domain.task;

import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.Objects;

/**
 * Comment entity belonging to a {@link Task} aggregate.
 * Author identity carries the edit / delete authorization: only the author can mutate
 * the comment.
 */
public final class Comment {

    private final CommentId id;
    private final UserId authorId;
    private Content content;

    private Comment(CommentId id, UserId authorId, Content content) {
        this.id = Objects.requireNonNull(id, "id");
        this.authorId = Objects.requireNonNull(authorId, "authorId");
        this.content = Objects.requireNonNull(content, "content");
    }

    /** Builds a brand new comment with its identity assigned upfront. */
    public static Comment create(UserId authorId, Content content) {
        return new Comment(CommentId.generate(), authorId, content);
    }

    /** Rehydrates a persisted comment. */
    public static Comment restore(CommentId id, UserId authorId, Content content) {
        return new Comment(id, authorId, content);
    }

    public CommentId id() { return id; }
    public UserId authorId() { return authorId; }
    public Content content() { return content; }

    /**
     * Replaces the comment content. Only the original author is allowed to edit.
     *
     * @throws TaskException.NotCommentAuthor if {@code editorId} is not the author.
     */
    public void updateContent(UserId editorId, Content newContent) {
        if (!authorId.equals(editorId)) throw new TaskException.NotCommentAuthor();
        this.content = Objects.requireNonNull(newContent, "newContent");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Comment that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
