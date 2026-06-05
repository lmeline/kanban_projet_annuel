package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.task.FakeBoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.FakeTaskIntegrityChecker;
import fr.esgi.fx.kanban.application.task.InMemoryTaskRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CreateTaskCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private FakeTaskIntegrityChecker integrityChecker;
    private CreateTaskCommandHandler handler;

    private BoardId boardId;
    private UserId authorId;
    private ColumnId columnId;
    private TaskTypeId taskTypeId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        integrityChecker = new FakeTaskIntegrityChecker();
        handler = new CreateTaskCommandHandler(taskRepository, membershipChecker, integrityChecker);

        boardId = BoardId.generate();
        authorId = UserId.generate();
        columnId = ColumnId.generate();
        taskTypeId = TaskTypeId.generate();

        membershipChecker.addMember(authorId, boardId);
        integrityChecker.addValidIntegrity(boardId, columnId, taskTypeId);
    }

    @Test
    void it_should_create_a_task_successfully() {
        CreateTaskCommand command = new CreateTaskCommand(
                authorId, boardId, TaskTitle.fromString("Task 1"), columnId, taskTypeId, Priority.MEDIUM, null
        );

        TaskId taskId = handler.handle(command);

        Optional<Task> savedTask = taskRepository.findById(taskId);
        assertTrue(savedTask.isPresent());
        assertEquals(boardId, savedTask.get().boardId());
        assertEquals("Task 1", savedTask.get().title().value());
        assertTrue(savedTask.get().assigneeId().isEmpty());
    }

    @Test
    void it_should_create_a_task_with_assignee_successfully() {
        UserId assigneeId = UserId.generate();
        membershipChecker.addMember(assigneeId, boardId);

        CreateTaskCommand command = new CreateTaskCommand(
                authorId, boardId, TaskTitle.fromString("Task 1"), columnId, taskTypeId, Priority.MEDIUM, assigneeId
        );

        TaskId taskId = handler.handle(command);

        Optional<Task> savedTask = taskRepository.findById(taskId);
        assertTrue(savedTask.isPresent());
        assertTrue(savedTask.get().assigneeId().isPresent());
        assertEquals(assigneeId, savedTask.get().assigneeId().get());
    }

    @Test
    void it_should_throw_unauthorized_if_author_not_member() {
        UserId strangerId = UserId.generate();
        CreateTaskCommand command = new CreateTaskCommand(
                strangerId, boardId, TaskTitle.fromString("Task 1"), columnId, taskTypeId, Priority.MEDIUM, null
        );

        assertThrows(TaskException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    void it_should_throw_integrity_violation_if_column_or_type_invalid() {
        ColumnId invalidColumnId = ColumnId.generate();
        CreateTaskCommand command = new CreateTaskCommand(
                authorId, boardId, TaskTitle.fromString("Task 1"), invalidColumnId, taskTypeId, Priority.MEDIUM, null
        );

        assertThrows(TaskException.IntegrityViolation.class, () -> handler.handle(command));
    }

    @Test
    void it_should_throw_invalid_user_if_assignee_not_member() {
        UserId strangerId = UserId.generate();
        CreateTaskCommand command = new CreateTaskCommand(
                authorId, boardId, TaskTitle.fromString("Task 1"), columnId, taskTypeId, Priority.MEDIUM, strangerId
        );

        assertThrows(TaskException.InvalidUser.class, () -> handler.handle(command));
    }
}
