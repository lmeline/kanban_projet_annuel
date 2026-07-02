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

class EditCommentCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private EditCommentCommandHandler handler;

    private Task task;
    private UserId authorId;
    private CommentId commentId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        handler = new EditCommentCommandHandler(taskRepository);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        commentId = task.addComment(authorId, Content.fromString("Old"));
        taskRepository.create(task);
    }

    @Test
    void it_should_edit_comment_successfully() {
        Content newContent = Content.fromString("New");
        EditCommentCommand command = new EditCommentCommand(authorId, task.id(), commentId, newContent);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(newContent, updatedTask.comments().get(0).content());
    }

    @Test
    void it_should_throw_not_comment_author_if_editor_is_not_original_author() {
        UserId otherId = UserId.generate();
        EditCommentCommand command = new EditCommentCommand(otherId, task.id(), commentId, Content.fromString("New"));

        assertThrows(TaskException.NotCommentAuthor.class, () -> handler.handle(command));
    }
}
