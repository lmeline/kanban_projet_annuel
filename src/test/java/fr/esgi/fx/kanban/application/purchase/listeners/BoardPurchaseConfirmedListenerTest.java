package fr.esgi.fx.kanban.application.purchase.listeners;

import fr.esgi.fx.kanban.application.board.commands.CreateBoardCommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.events.BoardPurchaseConfirmedEvent;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BoardPurchaseConfirmedListener Unit Tests")
class BoardPurchaseConfirmedListenerTest {

    @Test
    @DisplayName("Should trigger CreateBoardCommand with correct data when purchase is confirmed")
    void shouldHandleConfirmedPurchaseEvent() {
        // Given
        final Board[] capturedBoard = new Board[1];
        BoardRepository repository = new BoardRepository() {
            @Override
            public Optional<Board> findById(BoardId boardId) {
                return Optional.empty();
            }

            @Override
            public void create(Board board) {
                capturedBoard[0] = board;
            }

            @Override
            public void save(Board board) {
            }
        };

        CreateBoardCommandHandler commandHandler = new CreateBoardCommandHandler(repository);
        BoardPurchaseConfirmedListener listener = new BoardPurchaseConfirmedListener(commandHandler);

        BoardId boardId = BoardId.generate();
        UserId userId = UserId.generate();
        BoardTitle title = BoardTitle.fromString("Paid Board");
        Color color = Color.fromString("#123456");

        BoardPurchaseConfirmedEvent event = BoardPurchaseConfirmedEvent.create(boardId, userId, title, color);

        // When
        listener.handle(event);

        // Then
        assertNotNull(capturedBoard[0], "The board should have been created and captured in the repository stub");
        assertEquals(boardId, capturedBoard[0].id());
        assertEquals(title, capturedBoard[0].title());
        assertEquals(color, capturedBoard[0].color());
        
        // The owner member should have been added as OWNER role
        assertEquals(1, capturedBoard[0].members().size());
        var ownerMember = capturedBoard[0].members().get(0);
        assertEquals(userId, ownerMember.id());
        assertEquals(BoardRole.OWNER, ownerMember.role());
    }
}
