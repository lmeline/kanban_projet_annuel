package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.UpdateTaskTypeInfosCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record UpdateTaskTypeInfosRequest(
        String boardId,
        String taskTypeId,
        String label,
        String color
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        try { TaskTypeId.fromString(taskTypeId); }
        catch (IdentifierException e) { errors.put("taskTypeId", e.getMessage()); }
        try { Label.fromString(label); }
        catch (LabelException e) { errors.put("label", e.getMessage()); }
        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }
        return errors;
    }

    public UpdateTaskTypeInfosCommand toCommand(String authorId) {
        return new UpdateTaskTypeInfosCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                TaskTypeId.fromString(taskTypeId),
                Label.fromString(label),
                Color.fromString(color)
        );
    }
}
