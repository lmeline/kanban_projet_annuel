package fr.esgi.fx.kanban.application.board.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.application.shared.queries.parameters.Pagination;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Query asking for the boards a given user is a member of.
 * Carries the connected user identity and the pagination parameters.
 */
public record RetrieveUserBoardsQuery(
        UserId connectedUser,
        Pagination pagination
) implements Query { }
