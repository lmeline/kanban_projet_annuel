package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.AddCommentCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.ContentException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record AddCommentRequest(
        String taskId,
        String content
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { Content.fromString(content); }
        catch (ContentException e) { errors.put("content", e.getMessage()); }

        return errors;
    }

    public AddCommentCommand toCommand(String authorId) {
        return new AddCommentCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                Content.fromString(content)
        );
    }
}
