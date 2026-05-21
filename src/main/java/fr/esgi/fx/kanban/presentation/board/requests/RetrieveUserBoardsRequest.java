package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.queries.RetrieveUserBoardsQuery;
import fr.esgi.fx.kanban.application.shared.queries.parameters.Pagination;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record RetrieveUserBoardsRequest(
        Integer page,
        Integer size
) {
    public RetrieveUserBoardsQuery toQuery(Long userId) {
        return new RetrieveUserBoardsQuery(
                UserId.fromLong(userId),
                Pagination.create(page, size)
        );
    }
}
