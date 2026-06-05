package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.task.FakeBoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.InMemoryTaskRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditContentCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private EditContentCommandHandler handler;

    private Task task;
    private UserId authorId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        handler = new EditContentCommandHandler(taskRepository, membershipChecker);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_edit_content_successfully() {
        Content newContent = Content.fromString("<p>Updated content</p>");
        EditContentCommand command = new EditContentCommand(authorId, task.id(), newContent);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertTrue(updatedTask.content().isPresent());
        assertEquals(newContent, updatedTask.content().get());
    }

    @Test
    void it_should_clear_content_when_null_passed_in_command() {
        // First set some content
        task.editContent(Content.fromString("Old content"));
        taskRepository.save(task);

        EditContentCommand command = new EditContentCommand(authorId, task.id(), null);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertTrue(updatedTask.content().isEmpty());
    }
}
