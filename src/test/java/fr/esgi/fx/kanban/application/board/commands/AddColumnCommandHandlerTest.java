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

@DisplayName("AddColumnCommandHandler Unit Tests")
class AddColumnCommandHandlerTest {

    private BoardRepository boardRepository;
    private AddColumnCommandHandler handler;
    private Board board;
    private UserId ownerId;
    private UserId adminId;

    @BeforeEach
    void setUp() {
        ownerId = UserId.generate();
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

        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override
            public void save(Board b) {}
        };

        handler = new AddColumnCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should add a column when author is ADMIN")
    void shouldAddColumnAsAdmin() {
        Label label = Label.fromString("In Progress");
        Color color = Color.fromString("#0000FF");
        AddColumnCommand command = new AddColumnCommand(adminId, board.id(), label, color);

        ColumnId result = handler.handle(command);

        assertNotNull(result);
        assertEquals(2, board.columns().size());
    }

    @Test
    @DisplayName("Should add a column when author is OWNER")
    void shouldAddColumnAsOwner() {
        Label label = Label.fromString("In Progress");
        Color color = Color.fromString("#0000FF");
        AddColumnCommand command = new AddColumnCommand(ownerId, board.id(), label, color);

        ColumnId result = handler.handle(command);

        assertNotNull(result);
        assertEquals(2, board.columns().size());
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
        handler = new AddColumnCommandHandler(boardRepository);

        AddColumnCommand command = new AddColumnCommand(adminId, BoardId.generate(), Label.fromString("Col"), Color.fromString("#123456"));

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        AddColumnCommand command = new AddColumnCommand(memberId, board.id(), Label.fromString("Col"), Color.fromString("#123456"));

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw MaxColumnReached when board already has 5 columns")
    void shouldThrowMaxColumnReached() {
        for (int i = 0; i < 4; i++) {
            board.addColumn(Label.fromString("Col " + i), Color.fromString("#00000" + i));
        }

        AddColumnCommand command = new AddColumnCommand(adminId, board.id(), Label.fromString("Col 6"), Color.fromString("#ABCDEF"));

        assertThrows(BoardException.MaxColumnReached.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw ColumnLabelAlreadyTaken for duplicate label")
    void shouldThrowColumnLabelAlreadyTaken() {
        Label existingLabel = board.columns().get(0).label();
        AddColumnCommand command = new AddColumnCommand(adminId, board.id(), existingLabel, Color.fromString("#ABCDEF"));

        assertThrows(BoardException.ColumnLabelAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw ColumnColorAlreadyTaken for duplicate color")
    void shouldThrowColumnColorAlreadyTaken() {
        Color existingColor = board.columns().get(0).color();
        AddColumnCommand command = new AddColumnCommand(adminId, board.id(), Label.fromString("New Col"), existingColor);

        assertThrows(BoardException.ColumnColorAlreadyTaken.class, () -> handler.handle(command));
    }
}