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

@DisplayName("Remove Column & Task Type Command Handlers Tests")
class RemoveDependenciesTest {

    private BoardRepository boardRepository;
    private TaskDependenciesCheckerMock taskDependenciesChecker;
    private RemoveColumnCommandHandler removeColumnHandler;
    private RemoveTaskTypeCommandHandler removeTaskTypeHandler;

    private Board board;
    private UserId ownerId;
    private ColumnId columnId;
    private TaskTypeId taskTypeId;

    @BeforeEach
    void setUp() {
        ownerId = UserId.generate();
        columnId = ColumnId.generate();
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
            public void create(Board board) {}
            @Override public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override public void save(Board board) {}
        };

        taskDependenciesChecker = new TaskDependenciesCheckerMock();

        removeColumnHandler = new RemoveColumnCommandHandler(boardRepository, taskDependenciesChecker);
        removeTaskTypeHandler = new RemoveTaskTypeCommandHandler(boardRepository, taskDependenciesChecker);
    }

    @Test
    @DisplayName("Should fail to remove column if it has tasks")
    void shouldFailRemoveColumnWithTasks() {
        taskDependenciesChecker.hasDependencies = true;

        RemoveColumnCommand command = new RemoveColumnCommand(ownerId, board.id(), columnId);
        assertThrows(BoardException.ColumnHasDependencies.class, () -> removeColumnHandler.handle(command));
    }

    @Test
    @DisplayName("Should fail to remove task type if it has tasks")
    void shouldFailRemoveTaskTypeWithTasks() {
        taskDependenciesChecker.hasDependencies = true;
        RemoveTaskTypeCommand command = new RemoveTaskTypeCommand(ownerId, board.id(), taskTypeId);
        assertThrows(BoardException.TaskTypeHasDependencies.class, () -> removeTaskTypeHandler.handle(command));
    }

    @Test
    @DisplayName("Should fail to remove column if it has NO tasks")
    void shouldSucceedRemoveColumnWithoutTasks() {
        board.addColumn(Label.fromString("Done"), Color.fromString("#0000FF"));
        
        taskDependenciesChecker.hasDependencies = false;
        RemoveColumnCommand command = new RemoveColumnCommand(ownerId, board.id(), columnId);

        assertDoesNotThrow(() -> removeColumnHandler.handle(command));
        assertEquals(1, board.columns().size());
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER for column removal")
    void shouldThrowUnauthorizedForMemberOnColumn() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);
        RemoveColumnCommand command = new RemoveColumnCommand(memberId, board.id(), columnId);

        assertThrows(BoardException.Unauthorized.class, () -> removeColumnHandler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER for task type removal")
    void shouldThrowUnauthorizedForMemberOnTaskType() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);
        RemoveTaskTypeCommand command = new RemoveTaskTypeCommand(memberId, board.id(), taskTypeId);

        assertThrows(BoardException.Unauthorized.class, () -> removeTaskTypeHandler.handle(command));
    }

    private static class TaskDependenciesCheckerMock implements TaskDependenciesChecker {
        public boolean hasDependencies = false;
        @Override public boolean columnHasDependencies(ColumnId id) { return hasDependencies; }
        @Override public boolean taskTypeHasDependencies(TaskTypeId id) { return hasDependencies; }
    }
}
