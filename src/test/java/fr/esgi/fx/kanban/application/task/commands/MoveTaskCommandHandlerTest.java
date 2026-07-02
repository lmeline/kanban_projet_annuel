package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.task.FakeBoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.FakeTaskIntegrityChecker;
import fr.esgi.fx.kanban.application.task.FakeTaskMovementRecorder;
import fr.esgi.fx.kanban.application.task.InMemoryTaskRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveTaskCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private FakeTaskIntegrityChecker integrityChecker;
    private FakeTaskMovementRecorder movementRecorder;
    private MoveTaskCommandHandler handler;

    private Task task;
    private UserId authorId;
    private BoardId boardId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        integrityChecker = new FakeTaskIntegrityChecker();
        movementRecorder = new FakeTaskMovementRecorder();
        handler = new MoveTaskCommandHandler(taskRepository, membershipChecker, integrityChecker, movementRecorder);

        boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_move_task_to_same_column_successfully() {
        Position newPosition = Position.of(2.0);
        // We simulate positionBetween by manually setting up the repository or just letting it return Position.between(null, null) which is initial()
        // but MoveTaskCommandHandler calls taskRepository.positionBetween
        
        MoveTaskCommand command = new MoveTaskCommand(authorId, task.id(), task.columnId(), null, null);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(task.columnId(), updatedTask.columnId());
        // In InMemoryTaskRepository, positionBetween(columnId, null, null) returns Position.initial() which is 1.0
        assertEquals(Position.initial(), updatedTask.position());
        assertTrue(movementRecorder.records().isEmpty());
    }

    @Test
    void it_should_move_task_to_different_column_successfully() {
        ColumnId initialColumnId = task.columnId();
        ColumnId targetColumnId = ColumnId.generate();
        integrityChecker.addValidIntegrity(boardId, targetColumnId, task.taskTypeId());
        
        MoveTaskCommand command = new MoveTaskCommand(authorId, task.id(), targetColumnId, null, null);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(targetColumnId, updatedTask.columnId());
        assertEquals(1, movementRecorder.records().size());
        assertEquals(initialColumnId, movementRecorder.records().get(0).fromColumnId());
        assertEquals(targetColumnId, movementRecorder.records().get(0).toColumnId());
    }

    @Test
    void it_should_throw_integrity_violation_if_target_column_invalid() {
        ColumnId invalidColumnId = ColumnId.generate();
        MoveTaskCommand command = new MoveTaskCommand(authorId, task.id(), invalidColumnId, null, null);

        assertThrows(TaskException.IntegrityViolation.class, () -> handler.handle(command));
    }
}
