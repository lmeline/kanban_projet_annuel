package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;
import fr.esgi.fx.kanban.application.shared.queries.parameters.Research;
import fr.esgi.fx.kanban.application.user.queries.SearchUsersQuery;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record SearchUsersRequest (
        String query,
        String boardId
) {
    /**
     * Validates the query parameters.
     *
     * @return A map of field names to validation error messages.
     */
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        if (query == null) {
            errors.put("query", "Le paramètre de requête `query` est obligatoire");
        } else {
            try { Research.fromString(query); }
            catch (QueryParameterException e) { errors.put("query", e.getMessage()); }
        }

        if (boardId != null) {                          // optionnel, donc pas de check missing
            try { BoardId.fromString(boardId); }
            catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }
        }

        return errors;
    }

    public SearchUsersQuery toQuery() {
        return new SearchUsersQuery(
                Research.fromString(query),
                boardId != null ? Optional.of(BoardId.fromString(boardId)) : Optional.empty()
        );
    }
}
