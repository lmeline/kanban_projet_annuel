package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.AddTaskTypeCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record AddTaskTypeRequest(
        String boardId,
        String label,
        String color
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        try { Label.fromString(label); }
        catch (LabelException e) { errors.put("label", e.getMessage()); }
        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }
        return errors;
    }

    public AddTaskTypeCommand toCommand(String authorId) {
        return new AddTaskTypeCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                Label.fromString(label),
                Color.fromString(color)
        );
    }
}
