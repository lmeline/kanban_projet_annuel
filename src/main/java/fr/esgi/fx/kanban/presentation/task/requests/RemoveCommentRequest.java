package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.RemoveCommentCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record RemoveCommentRequest(
        String taskId,
        String commentId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { CommentId.fromString(commentId); }
        catch (IdentifierException e) { errors.put("commentId", e.getMessage()); }

        return errors;
    }

    public RemoveCommentCommand toCommand(String authorId) {
        return new RemoveCommentCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                CommentId.fromString(commentId)
        );
    }
}
