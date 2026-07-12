package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.ports.TaskDependenciesChecker;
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

@DisplayName("RemoveTaskTypeCommandHandler Unit Tests")
class RemoveTaskTypeCommandHandlerTest {

    private BoardRepository boardRepository;
    private TaskDependenciesCheckerStub taskDependenciesChecker;
    private RemoveTaskTypeCommandHandler handler;

    private Board board;
    private UserId ownerId;
    private TaskTypeId taskTypeId;

    @BeforeEach
    void setUp() {
        ownerId = UserId.generate();
        ColumnId columnId = ColumnId.generate();
        taskTypeId = TaskTypeId.generate();

        board = Board.restore(
                BoardId.generate(),
                BoardTitle.fromString("Test Board"),
                Color.fromString("#FFFFFF"),
                new ArrayList<>(List.of(BoardMember.of(ownerId, BoardRole.OWNER))),
                new ArrayList<>(List.of(Column.restore(columnId, Label.fromString("To Do"), Color.fromString("#FF0000")))),
                new ArrayList<>(List.of(TaskType.restore(taskTypeId, Label.fromString("Bug"), Color.fromString("#00FF00"))))
        );

        boardRepository = new BoardRepository() {
            @Override public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override public void create(Board board) {}
            @Override public void save(Board board) {}
        };

        taskDependenciesChecker = new TaskDependenciesCheckerStub();
        handler = new RemoveTaskTypeCommandHandler(boardRepository, taskDependenciesChecker);
    }

    @Test
    @DisplayName("Should fail to remove task type if it has tasks/dependencies")
    void shouldFailRemoveTaskTypeWithDependencies() {
        taskDependenciesChecker.taskTypeHasDeps = true;

        RemoveTaskTypeCommand command = new RemoveTaskTypeCommand(ownerId, board.id(), taskTypeId);
        assertThrows(BoardException.TaskTypeHasDependencies.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should successfully remove task type if it has no tasks and board has other task types")
    void shouldSucceedRemoveTaskTypeWithoutDependencies() {
        // Add a second task type first, as a board cannot have 0 task types
        board.addTaskType(Label.fromString("Feature"), Color.fromString("#0000FF"));

        taskDependenciesChecker.taskTypeHasDeps = false;
        RemoveTaskTypeCommand command = new RemoveTaskTypeCommand(ownerId, board.id(), taskTypeId);

        assertDoesNotThrow(() -> handler.handle(command));
        assertEquals(1, board.taskTypes().size());
        assertFalse(board.taskTypes().stream().anyMatch(t -> t.id().equals(taskTypeId)));
    }

    @Test
    @DisplayName("Should throw Unauthorized when user is not ADMIN or OWNER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);
        RemoveTaskTypeCommand command = new RemoveTaskTypeCommand(memberId, board.id(), taskTypeId);

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    private static class TaskDependenciesCheckerStub implements TaskDependenciesChecker {
        public boolean taskTypeHasDeps = false;
        @Override public boolean columnHasDependencies(ColumnId id) { return false; }
        @Override public boolean taskTypeHasDependencies(TaskTypeId id) { return taskTypeHasDeps; }
    }
}
