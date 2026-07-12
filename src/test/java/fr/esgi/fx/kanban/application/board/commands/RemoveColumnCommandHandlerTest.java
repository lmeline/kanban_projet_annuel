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

@DisplayName("RemoveColumnCommandHandler Unit Tests")
class RemoveColumnCommandHandlerTest {

    private BoardRepository boardRepository;
    private TaskDependenciesCheckerStub taskDependenciesChecker;
    private RemoveColumnCommandHandler handler;

    private Board board;
    private UserId ownerId;
    private ColumnId columnId;

    @BeforeEach
    void setUp() {
        ownerId = UserId.generate();
        columnId = ColumnId.generate();
        TaskTypeId taskTypeId = TaskTypeId.generate();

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
        handler = new RemoveColumnCommandHandler(boardRepository, taskDependenciesChecker);
    }

    @Test
    @DisplayName("Should fail to remove column if it has tasks/dependencies")
    void shouldFailRemoveColumnWithDependencies() {
        taskDependenciesChecker.columnHasDeps = true;

        RemoveColumnCommand command = new RemoveColumnCommand(ownerId, board.id(), columnId);
        assertThrows(BoardException.ColumnHasDependencies.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should successfully remove column if it has no tasks and board has other columns")
    void shouldSucceedRemoveColumnWithoutDependencies() {
        // Add a second column first, as a board cannot have 0 columns
        board.addColumn(Label.fromString("Done"), Color.fromString("#0000FF"));

        taskDependenciesChecker.columnHasDeps = false;
        RemoveColumnCommand command = new RemoveColumnCommand(ownerId, board.id(), columnId);

        assertDoesNotThrow(() -> handler.handle(command));
        assertEquals(1, board.columns().size());
        assertFalse(board.columns().stream().anyMatch(c -> c.id().equals(columnId)));
    }

    @Test
    @DisplayName("Should throw Unauthorized when user is not ADMIN or OWNER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);
        RemoveColumnCommand command = new RemoveColumnCommand(memberId, board.id(), columnId);

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    private static class TaskDependenciesCheckerStub implements TaskDependenciesChecker {
        public boolean columnHasDeps = false;
        @Override public boolean columnHasDependencies(ColumnId id) { return columnHasDeps; }
        @Override public boolean taskTypeHasDependencies(TaskTypeId id) { return false; }
    }
}
