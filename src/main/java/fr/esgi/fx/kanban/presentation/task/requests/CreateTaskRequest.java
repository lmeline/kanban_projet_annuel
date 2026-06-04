package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.commands.CreateTaskCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.PriorityException;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskTitleException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record CreateTaskRequest(
        String boardId,
        String title,
        String columnId,
        String taskTypeId,
        String priority,
        String assigneeId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        try { TaskTitle.fromString(title); }
        catch (TaskTitleException e) { errors.put("title", e.getMessage()); }
        try { ColumnId.fromString(columnId); }
        catch (IdentifierException e) { errors.put("columnId", e.getMessage()); }
        try { TaskTypeId.fromString(taskTypeId); }
        catch (IdentifierException e) { errors.put("taskTypeId", e.getMessage()); }
        try { Priority.fromString(priority); }
        catch (PriorityException e) { errors.put("priority", e.getMessage()); }
        if (assigneeId != null && !assigneeId.isBlank()) {
            try { UserId.fromString(assigneeId); }
            catch (IdentifierException e) { errors.put("assigneeId", e.getMessage()); }
        }

        return errors;
    }

    public CreateTaskCommand toCommand(String authorId) {
        return new CreateTaskCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                TaskTitle.fromString(title),
                ColumnId.fromString(columnId),
                TaskTypeId.fromString(taskTypeId),
                Priority.fromString(priority),
                (assigneeId == null || assigneeId.isBlank()) ? null : UserId.fromString(assigneeId)
        );
    }
}
