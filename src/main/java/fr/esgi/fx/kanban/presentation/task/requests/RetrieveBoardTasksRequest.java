package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.task.queries.RetrieveBoardTasksQuery;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

import java.util.HashMap;
import java.util.Map;

public record RetrieveBoardTasksRequest(
        String boardId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }

        return errors;
    }

    public RetrieveBoardTasksQuery toQuery() {
        return new RetrieveBoardTasksQuery(BoardId.fromString(boardId));
    }
}
