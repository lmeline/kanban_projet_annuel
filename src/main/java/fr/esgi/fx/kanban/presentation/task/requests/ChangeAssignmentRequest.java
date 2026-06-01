package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.ChangeAssignmentCommand;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record ChangeAssignmentRequest(
        String taskId,
        String assigneeId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        if (assigneeId != null && !assigneeId.isBlank()) {
            try { UserId.fromString(assigneeId); }
            catch (IdentifierException e) { errors.put("assigneeId", e.getMessage()); }
        }

        return errors;
    }

    public ChangeAssignmentCommand toCommand(String authorId) {
        return new ChangeAssignmentCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                (assigneeId == null || assigneeId.isBlank()) ? null : UserId.fromString(assigneeId)
        );
    }
}
