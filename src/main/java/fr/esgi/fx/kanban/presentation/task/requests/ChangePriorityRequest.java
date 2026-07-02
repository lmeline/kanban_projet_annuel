package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.ChangePriorityCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.PriorityException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record ChangePriorityRequest(
        String taskId,
        String priority
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { Priority.fromString(priority); }
        catch (PriorityException e) { errors.put("priority", e.getMessage()); }

        return errors;
    }

    public ChangePriorityCommand toCommand(String authorId) {
        return new ChangePriorityCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                Priority.fromString(priority)
        );
    }
}
