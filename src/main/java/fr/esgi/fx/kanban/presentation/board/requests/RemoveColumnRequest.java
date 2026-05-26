package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.RemoveColumnCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record RemoveColumnRequest(
        String boardId,
        String columnId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        try { ColumnId.fromString(columnId); }
        catch (IdentifierException e) { errors.put("columnId", e.getMessage()); }
        return errors;
    }

    public RemoveColumnCommand toCommand(String authorId) {
        return new RemoveColumnCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                ColumnId.fromString(columnId)
        );
    }
}
