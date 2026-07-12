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

@DisplayName("UpdateTaskTypeInfosCommandHandler Unit Tests")
class UpdateTaskTypeInfosCommandHandlerTest {

    private BoardRepository boardRepository;
    private UpdateTaskTypeInfosCommandHandler handler;
    private Board board;
    private UserId adminId;
    private TaskTypeId type1Id;
    private TaskTypeId type2Id;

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

        type1Id = board.taskTypes().get(0).id();
        type2Id = board.addTaskType(Label.fromString("Bug"), Color.fromString("#0000FF"));

        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override
            public void save(Board b) {}
        };

        handler = new UpdateTaskTypeInfosCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should update task type label and color when author is ADMIN")
    void shouldUpdateTaskType() {
        Label newLabel = Label.fromString("Feature");
        Color newColor = Color.fromString("#FF00FF");
        UpdateTaskTypeInfosCommand command = new UpdateTaskTypeInfosCommand(adminId, board.id(), type1Id, newLabel, newColor);

        handler.handle(command);

        TaskType updated = board.findTaskTypeById(type1Id);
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
        handler = new UpdateTaskTypeInfosCommandHandler(boardRepository);

        UpdateTaskTypeInfosCommand command = new UpdateTaskTypeInfosCommand(adminId, BoardId.generate(), type1Id, Label.fromString("New"), Color.fromString("#123456"));

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        UpdateTaskTypeInfosCommand command = new UpdateTaskTypeInfosCommand(memberId, board.id(), type1Id, Label.fromString("New"), Color.fromString("#123456"));

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw TaskTypeLabelAlreadyTaken for duplicate label")
    void shouldThrowTaskTypeLabelAlreadyTaken() {
        Label type2Label = board.findTaskTypeById(type2Id).label();
        UpdateTaskTypeInfosCommand command = new UpdateTaskTypeInfosCommand(adminId, board.id(), type1Id, type2Label, Color.fromString("#123456"));

        assertThrows(BoardException.TaskTypeLabelAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw TaskTypeColorAlreadyTaken for duplicate color")
    void shouldThrowTaskTypeColorAlreadyTaken() {
        Color type2Color = board.findTaskTypeById(type2Id).color();
        UpdateTaskTypeInfosCommand command = new UpdateTaskTypeInfosCommand(adminId, board.id(), type1Id, Label.fromString("New"), type2Color);

        assertThrows(BoardException.TaskTypeColorAlreadyTaken.class, () -> handler.handle(command));
    }
}