package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.ChangeTaskTypeCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record ChangeTaskTypeRequest(
        String taskId,
        String taskTypeId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { TaskTypeId.fromString(taskTypeId); }
        catch (IdentifierException e) { errors.put("taskTypeId", e.getMessage()); }

        return errors;
    }

    public ChangeTaskTypeCommand toCommand(String authorId) {
        return new ChangeTaskTypeCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                TaskTypeId.fromString(taskTypeId)
        );
    }
}
