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

class RenameTaskCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private RenameTaskCommandHandler handler;

    private Task task;
    private UserId authorId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        handler = new RenameTaskCommandHandler(taskRepository, membershipChecker);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Old Title"), Priority.MEDIUM, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_rename_task_successfully() {
        TaskTitle newTitle = TaskTitle.fromString("New Title");
        RenameTaskCommand command = new RenameTaskCommand(authorId, task.id(), newTitle);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(newTitle, updatedTask.title());
    }

    @Test
    void it_should_throw_unauthorized_if_author_not_member() {
        UserId strangerId = UserId.generate();
        RenameTaskCommand command = new RenameTaskCommand(strangerId, task.id(), TaskTitle.fromString("New Title"));

        assertThrows(TaskException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    void it_should_throw_not_found_if_task_does_not_exist() {
        RenameTaskCommand command = new RenameTaskCommand(authorId, fr.esgi.fx.kanban.domain.task.valueobjects.TaskId.generate(), TaskTitle.fromString("New Title"));

        assertThrows(TaskException.NotFound.class, () -> handler.handle(command));
    }
}
