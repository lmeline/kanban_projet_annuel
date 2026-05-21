package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.AddTaskTypeCommand;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardTitleException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record AddTaskTypeRequest(
        Long boardId,
        String label,
        String color
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { BoardId.fromLong(boardId); }
        catch (BoardTitleException e) { errors.put("title", e.getMessage()); }
        try { Label.fromString(label); }
        catch (LabelException e) { errors.put("label", e.getMessage());}
        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }
        return errors;
    }

    public AddTaskTypeCommand toCommand(Long authorId) {
        return new AddTaskTypeCommand(
                UserId.fromLong(authorId),
                BoardId.fromLong(boardId),
                Label.fromString(label),
                Color.fromString(color)
        );
    }
}
