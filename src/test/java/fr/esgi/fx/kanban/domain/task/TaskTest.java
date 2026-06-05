package fr.esgi.fx.kanban.domain.task;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.valueobjects.*;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private BoardId boardId;
    private ColumnId columnId;
    private TaskTypeId taskTypeId;
    private TaskTitle title;
    private Priority priority;
    private Position position;

    @BeforeEach
    void setUp() {
        boardId = BoardId.generate();
        columnId = ColumnId.generate();
        taskTypeId = TaskTypeId.generate();
        title = TaskTitle.fromString("Sample Task");
        priority = Priority.MEDIUM;
        position = Position.initial();
    }

    @Test
    void it_should_create_a_task_with_default_values() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);

        assertNotNull(task.id());
        assertEquals(boardId, task.boardId());
        assertEquals(title, task.title());
        assertEquals(priority, task.priority());
        assertEquals(taskTypeId, task.taskTypeId());
        assertEquals(columnId, task.columnId());
        assertEquals(position, task.position());
        assertTrue(task.content().isEmpty());
        assertTrue(task.assigneeId().isEmpty());
        assertTrue(task.attachments().isEmpty());
        assertTrue(task.comments().isEmpty());
    }

    @Test
    void it_should_rename_a_task() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        TaskTitle newTitle = TaskTitle.fromString("New Title");

        task.rename(newTitle);

        assertEquals(newTitle, task.title());
    }

    @Test
    void it_should_edit_content() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        Content content = Content.fromString("<p>Task content</p>");

        task.editContent(content);

        assertTrue(task.content().isPresent());
        assertEquals(content, task.content().get());
    }

    @Test
    void it_should_clear_content() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        task.editContent(Content.fromString("content"));

        task.clearContent();

        assertTrue(task.content().isEmpty());
    }

    @Test
    void it_should_change_priority() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        task.changePriority(Priority.HIGH);

        assertEquals(Priority.HIGH, task.priority());
    }

    @Test
    void it_should_change_task_type() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        TaskTypeId newType = TaskTypeId.generate();

        task.changeTaskType(newType);

        assertEquals(newType, task.taskTypeId());
    }

    @Test
    void it_should_assign_user() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        UserId userId = UserId.generate();

        task.assignUser(userId);

        assertTrue(task.assigneeId().isPresent());
        assertEquals(userId, task.assigneeId().get());
    }

    @Test
    void it_should_unassign_user() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        task.assignUser(UserId.generate());

        task.unassignUser();

        assertTrue(task.assigneeId().isEmpty());
    }

    @Test
    void it_should_move_to_new_column_and_position() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        ColumnId newColumnId = ColumnId.generate();
        Position newPosition = Position.of(2.5);

        task.moveTo(newColumnId, newPosition);

        assertEquals(newColumnId, task.columnId());
        assertEquals(newPosition, task.position());
    }

    @Test
    void it_should_add_a_comment() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        UserId authorId = UserId.generate();
        Content commentContent = Content.fromString("Nice task!");

        CommentId commentId = task.addComment(authorId, commentContent);

        assertNotNull(commentId);
        assertEquals(1, task.comments().size());
        assertEquals(commentContent, task.comments().get(0).content());
        assertEquals(authorId, task.comments().get(0).authorId());
    }

    @Test
    void it_should_update_a_comment() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        UserId authorId = UserId.generate();
        CommentId commentId = task.addComment(authorId, Content.fromString("Old comment"));
        Content newContent = Content.fromString("Updated comment");

        task.updateComment(commentId, authorId, newContent);

        assertEquals(newContent, task.comments().get(0).content());
    }

    @Test
    void it_should_throw_exception_when_updating_comment_by_non_author() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        UserId authorId = UserId.generate();
        CommentId commentId = task.addComment(authorId, Content.fromString("Old comment"));
        UserId otherId = UserId.generate();

        assertThrows(fr.esgi.fx.kanban.domain.task.exceptions.TaskException.NotCommentAuthor.class,
                () -> task.updateComment(commentId, otherId, Content.fromString("Updated")));
    }

    @Test
    void it_should_remove_a_comment() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        UserId authorId = UserId.generate();
        CommentId commentId = task.addComment(authorId, Content.fromString("Old comment"));

        task.removeComment(commentId, authorId);

        assertTrue(task.comments().isEmpty());
    }

    @Test
    void it_should_remove_comment_by_non_author() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        UserId authorId = UserId.generate();
        CommentId commentId = task.addComment(authorId, Content.fromString("Old comment"));
        UserId otherId = UserId.generate();

        assertThrows(fr.esgi.fx.kanban.domain.task.exceptions.TaskException.NotCommentAuthor.class,
                () -> task.removeComment(commentId, otherId));
    }

    @Test
    void it_should_add_an_attachment() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        AttachmentId attachmentId = AttachmentId.generate();
        String filepath = "/path/to/file";
        FileName fileName = FileName.fromString("test.pdf");
        UserId userId = UserId.generate();

        task.attach(attachmentId, filepath, fileName, userId);

        assertEquals(1, task.attachments().size());
        assertEquals(attachmentId, task.attachments().get(0).id());
        assertEquals(filepath, task.attachments().get(0).filepath());
    }

    @Test
    void it_should_add_multiple_attachments() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        task.attach(AttachmentId.generate(), "p1", FileName.fromString("f1"), UserId.generate());
        task.attach(AttachmentId.generate(), "p2", FileName.fromString("f2"), UserId.generate());

        assertEquals(2, task.attachments().size());
    }

    @Test
    void it_should_return_unmodifiable_list_of_attachments() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        List<Attachment> attachments = task.attachments();

        assertThrows(UnsupportedOperationException.class, () -> attachments.add(Attachment.create(AttachmentId.generate(), "p", FileName.fromString("f"), UserId.generate())));
    }

    @Test
    void it_should_remove_an_attachment() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        AttachmentId attachmentId = AttachmentId.generate();
        task.attach(attachmentId, "/path", FileName.fromString("test.pdf"), UserId.generate());

        task.removeAttachment(attachmentId);

        assertTrue(task.attachments().isEmpty());
    }

    @Test
    void it_should_throw_exception_when_removing_non_existent_attachment() {
        Task task = Task.create(boardId, title, priority, taskTypeId, columnId, position);
        AttachmentId attachmentId = AttachmentId.generate();

        assertThrows(fr.esgi.fx.kanban.domain.task.exceptions.TaskException.AttachmentNotFound.class,
                () -> task.removeAttachment(attachmentId));
    }
}
