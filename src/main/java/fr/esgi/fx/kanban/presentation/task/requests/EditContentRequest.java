package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.EditContentCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record EditContentRequest(
        String taskId,
        String content
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }

        return errors;
    }

    public EditContentCommand toCommand(String authorId) {
        return new EditContentCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                (content == null || content.isBlank()) ? null : Content.fromString(content)
        );
    }
}
