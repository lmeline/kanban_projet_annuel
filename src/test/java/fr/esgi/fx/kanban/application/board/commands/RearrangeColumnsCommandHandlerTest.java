package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RearrangeColumnsCommandHandler Unit Tests")
class RearrangeColumnsCommandHandlerTest {

    private BoardRepository boardRepository;
    private RearrangeColumnsCommandHandler handler;
    private Board board;
    private UserId adminId;
    private ColumnId col1Id;
    private ColumnId col2Id;

    @BeforeEach
    void setUp() {
        UserId ownerId = UserId.generate();
        adminId = UserId.generate();

        board = Board.restore(
                BoardId.generate(),
                BoardTitle.fromString("Test Board"),
                Color.fromString("#FFFFFF"),
                new ArrayList<>(List.of(
                        BoardMember.of(ownerId, BoardRole.OWNER),
                        BoardMember.of(adminId, BoardRole.ADMIN)
                )),
                new ArrayList<>(List.of(Column.create(Label.fromString("To Do"), Color.fromString("#FF0000")))),
                new ArrayList<>(List.of(TaskType.create(Label.fromString("Task"), Color.fromString("#00FF00"))))
        );

        col1Id = board.columns().get(0).id();
        col2Id = board.addColumn(Label.fromString("Done"), Color.fromString("#0000FF"));

        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override
            public void save(Board b) {}
        };

        handler = new RearrangeColumnsCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should rearrange columns in new order when author is ADMIN")
    void shouldRearrangeColumns() {
        List<ColumnId> newOrder = List.of(col2Id, col1Id);
        RearrangeColumnsCommand command = new RearrangeColumnsCommand(adminId, board.id(), newOrder);

        handler.handle(command);

        assertEquals(col2Id, board.columns().get(0).id());
        assertEquals(col1Id, board.columns().get(1).id());
    }

    @Test
    @DisplayName("Should throw NotFound when board doesn't exist")
    void shouldThrowBoardNotFound() {
        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.empty(); }
            @Override
            public void save(Board b) {}
        };
        handler = new RearrangeColumnsCommandHandler(boardRepository);

        RearrangeColumnsCommand command = new RearrangeColumnsCommand(adminId, BoardId.generate(), List.of(col1Id, col2Id));

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        RearrangeColumnsCommand command = new RearrangeColumnsCommand(memberId, board.id(), List.of(col1Id, col2Id));

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw ColumnReorderMismatch when IDs don't match board columns")
    void shouldThrowColumnReorderMismatch() {
        ColumnId fakeId = ColumnId.generate();
        RearrangeColumnsCommand command = new RearrangeColumnsCommand(adminId, board.id(), List.of(col1Id, fakeId));

        assertThrows(BoardException.ColumnReorderMismatch.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw ColumnReorderMismatch when some column IDs are missing")
    void shouldThrowColumnReorderMismatchMissing() {
        RearrangeColumnsCommand command = new RearrangeColumnsCommand(adminId, board.id(), List.of(col1Id));

        assertThrows(BoardException.ColumnReorderMismatch.class, () -> handler.handle(command));
    }
}