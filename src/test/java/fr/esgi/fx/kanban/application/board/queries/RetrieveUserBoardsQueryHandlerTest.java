package fr.esgi.fx.kanban.application.board.queries;

import fr.esgi.fx.kanban.application.board.ports.BoardQueryRepository;
import fr.esgi.fx.kanban.application.board.readmodels.BoardReadModel;
import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.application.shared.queries.parameters.Pagination;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RetrieveUserBoardsQueryHandler Unit Tests")
class RetrieveUserBoardsQueryHandlerTest {

    private BoardQueryRepository boardQueryRepository;
    private RetrieveUserBoardsQueryHandler handler;

    @BeforeEach
    void setUp() {
        boardQueryRepository = new BoardQueryRepository() {
            @Override
            public Optional<BoardReadModel> retrieveBoardById(BoardId id) {
                return Optional.empty();
            }

            @Override
            public Paginator<BoardSummary> retrieveUserBoards(RetrieveUserBoardsQuery query) {
                List<BoardSummary> boards = new ArrayList<>();
                boards.add(new BoardSummary("board-1", "Board 1", "#FFFFFF", null, 0, List.of()));
                boards.add(new BoardSummary("board-2", "Board 2", "#000000", null, 0, List.of()));
                return new Paginator<>(boards, false);
            }
        };

        handler = new RetrieveUserBoardsQueryHandler(boardQueryRepository);
    }

    @Test
    @DisplayName("Should return paginated list of boards for user")
    void shouldRetrieveUserBoards() {
        UserId userId = UserId.generate();
        RetrieveUserBoardsQuery query = new RetrieveUserBoardsQuery(userId, Pagination.create(1, 10));

        Paginator<BoardSummary> result = handler.handle(query);

        assertNotNull(result);
        assertEquals(2, result.items().size());
        assertFalse(result.hasNext());
    }

    @Test
    @DisplayName("Should return empty list when user has no boards")
    void shouldReturnEmptyListWhenNoBoardsFound() {
        boardQueryRepository = new BoardQueryRepository() {
            @Override
            public Optional<BoardReadModel> retrieveBoardById(BoardId id) {
                return Optional.empty();
            }

            @Override
            public Paginator<BoardSummary> retrieveUserBoards(RetrieveUserBoardsQuery query) {
                return new Paginator<>(new ArrayList<>(), false);
            }
        };

        handler = new RetrieveUserBoardsQueryHandler(boardQueryRepository);
        UserId userId = UserId.generate();
        RetrieveUserBoardsQuery query = new RetrieveUserBoardsQuery(userId, Pagination.create(1, 10));

        Paginator<BoardSummary> result = handler.handle(query);

        assertNotNull(result);
        assertEquals(0, result.items().size());
        assertFalse(result.hasNext());
    }
}