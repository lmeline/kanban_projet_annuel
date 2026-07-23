package fr.esgi.fx.kanban.domain.task;

import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommentTest {

    @Test
    void it_should_create_a_comment() {
        UserId authorId = UserId.generate();
        Content content = Content.fromString("Hello world");

        Comment comment = Comment.create(authorId, content);

        assertNotNull(comment.id());
        assertEquals(authorId, comment.authorId());
        assertEquals(content, comment.content());
    }

    @Test
    void it_should_update_content_when_editor_is_author() {
        UserId authorId = UserId.generate();
        Comment comment = Comment.create(authorId, Content.fromString("Old"));
        Content newContent = Content.fromString("New");

        comment.updateContent(authorId, newContent);

        assertEquals(newContent, comment.content());
    }

    @Test
    void it_should_throw_exception_when_editor_is_not_author() {
        UserId authorId = UserId.generate();
        Comment comment = Comment.create(authorId, Content.fromString("Old"));
        UserId otherId = UserId.generate();

        assertThrows(TaskException.NotCommentAuthor.class, () -> comment.updateContent(otherId, Content.fromString("New")));
    }
}
