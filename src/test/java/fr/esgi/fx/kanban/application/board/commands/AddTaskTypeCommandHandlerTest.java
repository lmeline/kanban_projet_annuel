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

@DisplayName("AddTaskTypeCommandHandler Unit Tests")
class AddTaskTypeCommandHandlerTest {

    private BoardRepository boardRepository;
    private AddTaskTypeCommandHandler handler;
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

        handler = new AddTaskTypeCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should add a task type when author is ADMIN")
    void shouldAddTaskTypeAsAdmin() {
        Label label = Label.fromString("Bug");
        Color color = Color.fromString("#999999");
        AddTaskTypeCommand command = new AddTaskTypeCommand(adminId, board.id(), label, color);

        TaskTypeId result = handler.handle(command);

        assertNotNull(result);
        assertEquals(2, board.taskTypes().size());
    }

    @Test
    @DisplayName("Should add a task type when author is OWNER")
    void shouldAddTaskTypeAsOwner() {
        Label label = Label.fromString("Feature");
        Color color = Color.fromString("#999999");
        AddTaskTypeCommand command = new AddTaskTypeCommand(ownerId, board.id(), label, color);

        TaskTypeId result = handler.handle(command);

        assertNotNull(result);
        assertEquals(2, board.taskTypes().size());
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
        handler = new AddTaskTypeCommandHandler(boardRepository);

        AddTaskTypeCommand command = new AddTaskTypeCommand(adminId, BoardId.generate(), Label.fromString("Bug"), Color.fromString("#999999"));

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        AddTaskTypeCommand command = new AddTaskTypeCommand(memberId, board.id(), Label.fromString("Bug"), Color.fromString("#999999"));

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw TaskTypeLabelAlreadyTaken for duplicate label")
    void shouldThrowTaskTypeLabelAlreadyTaken() {
        Label existingLabel = board.taskTypes().get(0).label();
        AddTaskTypeCommand command = new AddTaskTypeCommand(adminId, board.id(), existingLabel, Color.fromString("#998877"));

        assertThrows(BoardException.TaskTypeLabelAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw TaskTypeColorAlreadyTaken for duplicate color")
    void shouldThrowTaskTypeColorAlreadyTaken() {
        Color existingColor = board.taskTypes().get(0).color();
        AddTaskTypeCommand command = new AddTaskTypeCommand(adminId, board.id(), Label.fromString("New"), existingColor);

        assertThrows(BoardException.TaskTypeColorAlreadyTaken.class, () -> handler.handle(command));
    }
}