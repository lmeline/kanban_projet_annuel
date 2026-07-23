package fr.esgi.fx.kanban.application.board.queries;

import fr.esgi.fx.kanban.application.board.InMemoryBoardQueryRepository;
import fr.esgi.fx.kanban.application.board.readmodels.BoardReadModel;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RetrieveBoardQueryHandler Unit Tests")
class RetrieveBoardQueryHandlerTest {

    private InMemoryBoardQueryRepository repository;
    private RetrieveBoardQueryHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBoardQueryRepository();
        handler = new RetrieveBoardQueryHandler(repository);
    }

    @Test
    @DisplayName("Should return BoardReadModel when board exists")
    void shouldReturnBoardWhenExists() {
        BoardId boardId = BoardId.generate();
        UserId ownerId = UserId.generate();
        BoardReadModel readModel = new BoardReadModel(
                boardId.toString(),
                "Project Alpha",
                "#FFFFFF",
                List.of(),
                List.of(),
                List.of()
        );

        repository.addBoard(boardId, readModel, ownerId);

        RetrieveBoardQuery query = new RetrieveBoardQuery(boardId);
        BoardReadModel result = handler.handle(query);

        assertNotNull(result);
        assertEquals(readModel.id(), result.id());
        assertEquals(readModel.title(), result.title());
        assertEquals(readModel.color(), result.color());
    }

    @Test
    @DisplayName("Should throw BoardException.NotFound when board does not exist")
    void shouldThrowNotFoundWhenNotExists() {
        BoardId boardId = BoardId.generate();
        RetrieveBoardQuery query = new RetrieveBoardQuery(boardId);

        assertThrows(BoardException.NotFound.class, () -> handler.handle(query));
    }
}
