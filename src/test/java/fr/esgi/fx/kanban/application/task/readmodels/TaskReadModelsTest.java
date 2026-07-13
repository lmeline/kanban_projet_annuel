package fr.esgi.fx.kanban.application.task.readmodels;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Task Read Models Unit Tests")
class TaskReadModelsTest {

    @Test
    @DisplayName("Should instantiate and access AttachmentReadModel correctly")
    void testAttachmentReadModel() {
        AttachmentReadModel attachment = new AttachmentReadModel("att-1", "/path/to/file.png", "file.png", "user-1");
        assertEquals("att-1", attachment.id());
        assertEquals("/path/to/file.png", attachment.filepath());
        assertEquals("file.png", attachment.fileName());
        assertEquals("user-1", attachment.uploadedById());

        AttachmentReadModel copy = new AttachmentReadModel("att-1", "/path/to/file.png", "file.png", "user-1");
        assertEquals(attachment, copy);
        assertEquals(attachment.hashCode(), copy.hashCode());
        assertNotNull(attachment.toString());
    }

    @Test
    @DisplayName("Should instantiate and access CommentReadModel correctly")
    void testCommentReadModel() {
        CommentReadModel comment = new CommentReadModel(
                "com-1", "task-1", "user-1", "Alice", "alice@example.com", "This is a comment", "2026-07-12T18:30:00Z"
        );
        assertEquals("com-1", comment.commentId());
        assertEquals("task-1", comment.taskId());
        assertEquals("user-1", comment.authorId());
        assertEquals("Alice", comment.authorUsername());
        assertEquals("alice@example.com", comment.authorEmail());
        assertEquals("This is a comment", comment.content());
        assertEquals("2026-07-12T18:30:00Z", comment.lastModifiedAt());

        CommentReadModel copy = new CommentReadModel(
                "com-1", "task-1", "user-1", "Alice", "alice@example.com", "This is a comment", "2026-07-12T18:30:00Z"
        );
        assertEquals(comment, copy);
        assertEquals(comment.hashCode(), copy.hashCode());
        assertNotNull(comment.toString());
    }

    @Test
    @DisplayName("Should instantiate and access TaskColumnTransitionReadModel correctly")
    void testTaskColumnTransitionReadModel() {
        TaskColumnTransitionReadModel transition = new TaskColumnTransitionReadModel(
                "trans-1", "col-1", "To Do", "#FF5733", "col-2", "In Progress", "#4A90E2", "user-1", "Alice", "2026-07-12T18:30:00Z"
        );
        assertEquals("trans-1", transition.id());
        assertEquals("col-1", transition.fromColumnId());
        assertEquals("To Do", transition.fromColumnLabel());
        assertEquals("#FF5733", transition.fromColumnColor());
        assertEquals("col-2", transition.toColumnId());
        assertEquals("In Progress", transition.toColumnLabel());
        assertEquals("#4A90E2", transition.toColumnColor());
        assertEquals("user-1", transition.actorId());
        assertEquals("Alice", transition.actorUsername());
        assertEquals("2026-07-12T18:30:00Z", transition.movedAt());

        TaskColumnTransitionReadModel copy = new TaskColumnTransitionReadModel(
                "trans-1", "col-1", "To Do", "#FF5733", "col-2", "In Progress", "#4A90E2", "user-1", "Alice", "2026-07-12T18:30:00Z"
        );
        assertEquals(transition, copy);
        assertEquals(transition.hashCode(), copy.hashCode());
        assertNotNull(transition.toString());
    }

    @Test
    @DisplayName("Should instantiate and access TaskReadModel correctly")
    void testTaskReadModel() {
        AttachmentReadModel attachment = new AttachmentReadModel("att-1", "/path/to/file.png", "file.png", "user-1");
        CommentReadModel comment = new CommentReadModel(
                "com-1", "task-1", "user-1", "Alice", "alice@example.com", "This is a comment", "2026-07-12T18:30:00Z"
        );
        TaskColumnTransitionReadModel transition = new TaskColumnTransitionReadModel(
                "trans-1", "col-1", "To Do", "#FF5733", "col-2", "In Progress", "#4A90E2", "user-1", "Alice", "2026-07-12T18:30:00Z"
        );

        TaskReadModel task = new TaskReadModel(
                "task-1",
                "Fix layout bug",
                "HIGH",
                "type-1",
                "user-1",
                "col-2",
                "Use flexbox instead of float",
                List.of(attachment),
                List.of(comment),
                List.of(transition),
                "board-1",
                "2026-07-12T18:30:00Z"
        );

        assertEquals("task-1", task.taskId());
        assertEquals("Fix layout bug", task.title());
        assertEquals("HIGH", task.priority());
        assertEquals("type-1", task.taskTypeId());
        assertEquals("user-1", task.assigneeId());
        assertEquals("col-2", task.columnId());
        assertEquals("Use flexbox instead of float", task.content());
        assertEquals(List.of(attachment), task.attachments());
        assertEquals(List.of(comment), task.comments());
        assertEquals(List.of(transition), task.columnTransitions());
        assertEquals("board-1", task.boardId());
        assertEquals("2026-07-12T18:30:00Z", task.lastModifiedAt());

        TaskReadModel copy = new TaskReadModel(
                "task-1",
                "Fix layout bug",
                "HIGH",
                "type-1",
                "user-1",
                "col-2",
                "Use flexbox instead of float",
                List.of(attachment),
                List.of(comment),
                List.of(transition),
                "board-1",
                "2026-07-12T18:30:00Z"
        );
        assertEquals(task, copy);
        assertEquals(task.hashCode(), copy.hashCode());
        assertNotNull(task.toString());
    }

    @Test
    @DisplayName("Should instantiate and access TaskSummary correctly")
    void testTaskSummary() {
        TaskSummary summary = new TaskSummary(
                "task-1",
                "Fix layout bug",
                "HIGH",
                "type-1",
                "col-2",
                1.5,
                3,
                "user-1",
                "2026-07-12T18:30:00Z",
                "board-1"
        );

        assertEquals("task-1", summary.id());
        assertEquals("Fix layout bug", summary.title());
        assertEquals("HIGH", summary.priority());
        assertEquals("type-1", summary.taskTypeId());
        assertEquals("col-2", summary.columnId());
        assertEquals(1.5, summary.position());
        assertEquals(3, summary.commentsCount());
        assertEquals("user-1", summary.assigneeId());
        assertEquals("2026-07-12T18:30:00Z", summary.lastActivityAt());
        assertEquals("board-1", summary.boardId());

        TaskSummary copy = new TaskSummary(
                "task-1",
                "Fix layout bug",
                "HIGH",
                "type-1",
                "col-2",
                1.5,
                3,
                "user-1",
                "2026-07-12T18:30:00Z",
                "board-1"
        );
        assertEquals(summary, copy);
        assertEquals(summary.hashCode(), copy.hashCode());
        assertNotNull(summary.toString());
    }
}
