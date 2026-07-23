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

@DisplayName("UpdateColumnInfosCommandHandler Unit Tests")
class UpdateColumnInfosCommandHandlerTest {

    private BoardRepository boardRepository;
    private UpdateColumnInfosCommandHandler handler;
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
        col2Id = board.addColumn(Label.fromString("In Progress"), Color.fromString("#0000FF"));

        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override
            public void save(Board b) {}
        };

        handler = new UpdateColumnInfosCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should update column label and color when author is ADMIN")
    void shouldUpdateColumn() {
        Label newLabel = Label.fromString("Done");
        Color newColor = Color.fromString("#00FF00");
        UpdateColumnInfosCommand command = new UpdateColumnInfosCommand(adminId, board.id(), col1Id, newLabel, newColor);

        handler.handle(command);

        Column updated = board.columns().stream()
                .filter(c -> c.id().equals(col1Id))
                .findFirst()
                .get();
        assertEquals(newLabel, updated.label());
        assertEquals(newColor, updated.color());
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
        handler = new UpdateColumnInfosCommandHandler(boardRepository);

        UpdateColumnInfosCommand command = new UpdateColumnInfosCommand(adminId, BoardId.generate(), col1Id, Label.fromString("New"), Color.fromString("#123456"));

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        UpdateColumnInfosCommand command = new UpdateColumnInfosCommand(memberId, board.id(), col1Id, Label.fromString("New"), Color.fromString("#123456"));

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw ColumnLabelAlreadyTaken for duplicate label")
    void shouldThrowColumnLabelAlreadyTaken() {
        Label col2Label = board.columns().stream()
                .filter(c -> c.id().equals(col2Id))
                .map(Column::label)
                .findFirst()
                .get();

        UpdateColumnInfosCommand command = new UpdateColumnInfosCommand(adminId, board.id(), col1Id, col2Label, Color.fromString("#123456"));

        assertThrows(BoardException.ColumnLabelAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw ColumnColorAlreadyTaken for duplicate color")
    void shouldThrowColumnColorAlreadyTaken() {
        Color col2Color = board.columns().stream()
                .filter(c -> c.id().equals(col2Id))
                .map(Column::color)
                .findFirst()
                .get();

        UpdateColumnInfosCommand command = new UpdateColumnInfosCommand(adminId, board.id(), col1Id, Label.fromString("New"), col2Color);

        assertThrows(BoardException.ColumnColorAlreadyTaken.class, () -> handler.handle(command));
    }
}