package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.UpdateTaskTypeInfosCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record UpdateTaskTypeInfosRequest(
        Long boardId,
        Long taskTypeId,
        String label,
        String color
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { Label.fromString(label); }
        catch (LabelException e) { errors.put("label", e.getMessage()); }
        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }
        return errors;
    }

    public UpdateTaskTypeInfosCommand toCommand(Long authorId) {
        return new UpdateTaskTypeInfosCommand(
                UserId.fromLong(authorId),
                BoardId.fromLong(boardId),
                TaskTypeId.fromLong(taskTypeId),
                Label.fromString(label),
                Color.fromString(color)
        );
    }
}
