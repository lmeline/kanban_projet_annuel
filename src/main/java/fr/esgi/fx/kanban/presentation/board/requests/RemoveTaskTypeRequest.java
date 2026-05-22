package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.RemoveTaskTypeCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record RemoveTaskTypeRequest(
        Long boardId,
        Long taskTypeId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { BoardId.fromLong(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        try { TaskTypeId.fromLong(taskTypeId); }
        catch (IdentifierException e) { errors.put("taskTypeId", e.getMessage()); }
        return errors;
    }

    public RemoveTaskTypeCommand toCommand(Long authorId) {
        return new RemoveTaskTypeCommand(
                UserId.fromLong(authorId),
                BoardId.fromLong(boardId),
                TaskTypeId.fromLong(taskTypeId)
        );
    }
}
