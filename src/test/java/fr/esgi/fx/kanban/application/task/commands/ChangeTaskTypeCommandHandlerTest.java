package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.task.FakeBoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.FakeTaskIntegrityChecker;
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

class ChangeTaskTypeCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private FakeTaskIntegrityChecker integrityChecker;
    private ChangeTaskTypeCommandHandler handler;

    private Task task;
    private UserId authorId;
    private BoardId boardId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        integrityChecker = new FakeTaskIntegrityChecker();
        handler = new ChangeTaskTypeCommandHandler(taskRepository, membershipChecker, integrityChecker);

        boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_change_task_type_successfully() {
        TaskTypeId newType = TaskTypeId.generate();
        integrityChecker.addValidIntegrity(boardId, task.columnId(), newType);

        ChangeTaskTypeCommand command = new ChangeTaskTypeCommand(authorId, task.id(), newType);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(newType, updatedTask.taskTypeId());
    }

    @Test
    void it_should_throw_integrity_violation_if_new_type_invalid() {
        TaskTypeId invalidType = TaskTypeId.generate();
        ChangeTaskTypeCommand command = new ChangeTaskTypeCommand(authorId, task.id(), invalidType);

        assertThrows(TaskException.IntegrityViolation.class, () -> handler.handle(command));
    }
}
