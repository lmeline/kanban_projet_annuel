package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.RearrangeColumnsCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record RearrangeColumnsRequest(
        String boardId,
        List<String> columnIds
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }

        if (columnIds == null || columnIds.isEmpty()) {
            errors.put("columnIds", "La liste de colonnes ne peut pas être vide");
        } else {
            for (int i = 0; i < columnIds.size(); i++) {
                try { ColumnId.fromString(columnIds.get(i)); }
                catch (IdentifierException e) { errors.put("columnIds[" + i + "]", e.getMessage()); }
            }
        }

        return errors;
    }

    public RearrangeColumnsCommand toCommand(String authorId) {
        return new RearrangeColumnsCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                columnIds.stream().map(ColumnId::fromString).toList()
        );
    }
}
