package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.task.InMemoryTaskRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddCommentCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private AddCommentCommandHandler handler;

    private Task task;
    private UserId authorId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        handler = new AddCommentCommandHandler(taskRepository);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);
    }

    @Test
    void it_should_add_comment_successfully() {
        Content commentContent = Content.fromString("Nice!");
        AddCommentCommand command = new AddCommentCommand(authorId, task.id(), commentContent);

        CommentId commentId = handler.handle(command);

        assertNotNull(commentId);
        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(1, updatedTask.comments().size());
        assertEquals(commentContent, updatedTask.comments().get(0).content());
    }
}
