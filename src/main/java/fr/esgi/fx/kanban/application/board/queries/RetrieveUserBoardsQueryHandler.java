package fr.esgi.fx.kanban.application.board.queries;

import fr.esgi.fx.kanban.application.board.ports.BoardQueryRepository;
import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;
import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;

/**
 * Handles {@link RetrieveUserBoardsQuery} by delegating to the read-side repository.
 * No additional logic: the query path is a thin pass-through to the projection store.
 */
public final class RetrieveUserBoardsQueryHandler implements QueryHandler<RetrieveUserBoardsQuery, Paginator<BoardSummary>> {

    private final BoardQueryRepository repository;

    public RetrieveUserBoardsQueryHandler(BoardQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public Paginator<BoardSummary> handle(RetrieveUserBoardsQuery query) {
        return repository.retrieveUserBoards(query);
    }
}
