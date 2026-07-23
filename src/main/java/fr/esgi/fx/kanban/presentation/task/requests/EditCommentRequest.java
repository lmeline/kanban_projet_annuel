package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.EditCommentCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.ContentException;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record EditCommentRequest(
        String taskId,
        String commentId,
        String content
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { CommentId.fromString(commentId); }
        catch (IdentifierException e) { errors.put("commentId", e.getMessage()); }
        try { Content.fromString(content); }
        catch (ContentException e) { errors.put("content", e.getMessage()); }

        return errors;
    }

    public EditCommentCommand toCommand(String authorId) {
        return new EditCommentCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                CommentId.fromString(commentId),
                Content.fromString(content)
        );
    }
}
