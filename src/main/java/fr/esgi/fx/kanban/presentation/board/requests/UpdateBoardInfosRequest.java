package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.UpdateBoardInfosCommand;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardTitleException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record UpdateBoardInfosRequest(
        String boardId,
        String title,
        String color
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        try { BoardTitle.fromString(title); }
        catch (BoardTitleException e) { errors.put("title", e.getMessage()); }
        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }
        return errors;
    }

    public UpdateBoardInfosCommand toCommand(String authorId) {
        return new UpdateBoardInfosCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                BoardTitle.fromString(title),
                Color.fromString(color)
        );
    }
}
