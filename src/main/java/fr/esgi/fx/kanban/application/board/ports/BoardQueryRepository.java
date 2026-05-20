package fr.esgi.fx.kanban.application.board.ports;

import fr.esgi.fx.kanban.application.board.queries.RetrieveUserBoardsQuery;
import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;

/**
 * Port for the read side of the Board context.
 * Returns projections optimised for display, never aggregates.
 * Implementations live in the infrastructure layer.
 */
public interface BoardQueryRepository {

    /**
     * Retrieves the paginated list of boards the connected user belongs to.
     *
     * @param query the query carrying the connected user id and pagination parameters.
     * @return a paginator of board summaries.
     */
    Paginator<BoardSummary> retrieveUserBoards(RetrieveUserBoardsQuery query);
}
