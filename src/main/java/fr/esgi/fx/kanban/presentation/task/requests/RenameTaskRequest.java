package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.RenameTaskCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskTitleException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record RenameTaskRequest(
        String taskId,
        String title
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { TaskTitle.fromString(title); }
        catch (TaskTitleException e) { errors.put("title", e.getMessage()); }

        return errors;
    }

    public RenameTaskCommand toCommand(String authorId) {
        return new RenameTaskCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                TaskTitle.fromString(title)
        );
    }
}
