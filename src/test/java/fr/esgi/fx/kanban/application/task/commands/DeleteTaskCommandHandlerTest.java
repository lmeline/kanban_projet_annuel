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

class DeleteTaskCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private DeleteTaskCommandHandler handler;

    private Task task;
    private UserId authorId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        handler = new DeleteTaskCommandHandler(taskRepository, membershipChecker);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_delete_task_successfully() {
        DeleteTaskCommand command = new DeleteTaskCommand(authorId, task.id());

        handler.handle(command);

        assertTrue(taskRepository.findById(task.id()).isEmpty());
    }

    @Test
    void it_should_throw_unauthorized_if_deleter_not_member() {
        UserId strangerId = UserId.generate();
        DeleteTaskCommand command = new DeleteTaskCommand(strangerId, task.id());

        assertThrows(TaskException.Unauthorized.class, () -> handler.handle(command));
    }
}
