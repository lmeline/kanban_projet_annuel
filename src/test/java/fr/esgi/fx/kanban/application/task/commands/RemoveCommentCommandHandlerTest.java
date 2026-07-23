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

class RemoveCommentCommandHandlerTest {

    private InMemoryTaskRepository taskRepository;
    private RemoveCommentCommandHandler handler;

    private Task task;
    private UserId authorId;
    private CommentId commentId;

    @BeforeEach
    void setUp() {
        taskRepository = new InMemoryTaskRepository();
        handler = new RemoveCommentCommandHandler(taskRepository);

        BoardId boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        commentId = task.addComment(authorId, Content.fromString("To remove"));
        taskRepository.create(task);
    }

    @Test
    void it_should_remove_comment_successfully() {
        RemoveCommentCommand command = new RemoveCommentCommand(authorId, task.id(), commentId);

        handler.handle(command);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertTrue(updatedTask.comments().isEmpty());
    }

    @Test
    void it_should_throw_not_comment_author_if_remover_is_not_original_author() {
        UserId otherId = UserId.generate();
        RemoveCommentCommand command = new RemoveCommentCommand(otherId, task.id(), commentId);

        assertThrows(TaskException.NotCommentAuthor.class, () -> handler.handle(command));
    }
}
