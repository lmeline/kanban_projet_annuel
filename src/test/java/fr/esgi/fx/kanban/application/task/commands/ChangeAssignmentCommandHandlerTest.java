package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.task.FakeBoardMembershipChecker;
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

class ChangeAssignmentCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private ChangeAssignmentCommandHandler handler;

    private Task task;
    private UserId authorId;
    private BoardId boardId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        handler = new ChangeAssignmentCommandHandler(taskRepository, membershipChecker);

        boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_assign_user_successfully() {
        UserId assigneeId = UserId.generate();
        membershipChecker.addMember(assigneeId, boardId);

        ChangeAssignmentCommand command = new ChangeAssignmentCommand(authorId, task.id(), assigneeId);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertTrue(updatedTask.assigneeId().isPresent());
        assertEquals(assigneeId, updatedTask.assigneeId().get());
    }

    @Test
    void it_should_unassign_user_successfully() {
        task.assignUser(UserId.generate());
        taskRepository.save(task);

        ChangeAssignmentCommand command = new ChangeAssignmentCommand(authorId, task.id(), null);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertTrue(updatedTask.assigneeId().isEmpty());
    }

    @Test
    void it_should_throw_invalid_user_if_assignee_not_member() {
        UserId strangerId = UserId.generate();
        ChangeAssignmentCommand command = new ChangeAssignmentCommand(authorId, task.id(), strangerId);

        assertThrows(TaskException.InvalidUser.class, () -> handler.handle(command));
    }
}
