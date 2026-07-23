package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.MoveTaskCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record MoveTaskRequest(
        String taskId,
        String columnId,
        String beforeTaskId,
        String afterTaskId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { ColumnId.fromString(columnId); }
        catch (IdentifierException e) { errors.put("columnId", e.getMessage()); }
        if (beforeTaskId != null && !beforeTaskId.isBlank()) {
            try { TaskId.fromString(beforeTaskId); }
            catch (IdentifierException e) { errors.put("beforeTaskId", e.getMessage()); }
        }
        if (afterTaskId != null && !afterTaskId.isBlank()) {
            try { TaskId.fromString(afterTaskId); }
            catch (IdentifierException e) { errors.put("afterTaskId", e.getMessage()); }
        }

        return errors;
    }

    public MoveTaskCommand toCommand(String authorId) {
        return new MoveTaskCommand(
                UserId.fromString(authorId),
                TaskId.fromString(taskId),
                ColumnId.fromString(columnId),
                (beforeTaskId == null || beforeTaskId.isBlank()) ? null : TaskId.fromString(beforeTaskId),
                (afterTaskId  == null || afterTaskId.isBlank())  ? null : TaskId.fromString(afterTaskId)
        );
    }
}
