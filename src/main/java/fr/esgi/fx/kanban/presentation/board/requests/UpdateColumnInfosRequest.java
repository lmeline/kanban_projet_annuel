package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.UpdateColumnInfosCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record UpdateColumnInfosRequest(
        String columnId,
        String boardId,
        String label,
        String color
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { ColumnId.fromString(columnId); }
        catch (IdentifierException e) { errors.put("columnId", e.getMessage()); }

        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }

        try { Label.fromString(label); }
        catch (LabelException e) { errors.put("label", e.getMessage()); }

        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }

        return errors;
    }

    public UpdateColumnInfosCommand toCommand(String authorId) {
        return new UpdateColumnInfosCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                ColumnId.fromString(columnId),
                Label.fromString(label),
                Color.fromString(color)
        );
    }
}
