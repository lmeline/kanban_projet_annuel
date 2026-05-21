package fr.esgi.fx.kanban.application.board.queries;

import fr.esgi.fx.kanban.application.board.ports.BoardQueryRepository;
import fr.esgi.fx.kanban.application.board.readmodels.BoardReadModel;
import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;

/**
 * Handles {@link RetrieveBoardQuery} by delegating to the read-side repository.
 * Translates a missing board into {@link BoardException.NotFound}.
 */
public final class RetrieveBoardQueryHandler implements QueryHandler<RetrieveBoardQuery, BoardReadModel> {

    private final BoardQueryRepository repository;

    public RetrieveBoardQueryHandler(BoardQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public BoardReadModel handle(RetrieveBoardQuery query) {
        return repository.retrieveBoardById(query.boardId())
                .orElseThrow(() -> new BoardException.NotFound(query.boardId()));
    }
}
