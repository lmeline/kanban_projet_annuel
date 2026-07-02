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

class ChangePriorityCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private ChangePriorityCommandHandler handler;

    private Task task;
    private UserId authorId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        handler = new ChangePriorityCommandHandler(taskRepository, membershipChecker);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_change_priority_successfully() {
        ChangePriorityCommand command = new ChangePriorityCommand(authorId, task.id(), Priority.HIGH);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(Priority.HIGH, updatedTask.priority());
    }

    @Test
    void it_should_throw_unauthorized_if_author_not_member() {
        UserId strangerId = UserId.generate();
        ChangePriorityCommand command = new ChangePriorityCommand(strangerId, task.id(), Priority.HIGH);

        assertThrows(TaskException.Unauthorized.class, () -> handler.handle(command));
    }
}
