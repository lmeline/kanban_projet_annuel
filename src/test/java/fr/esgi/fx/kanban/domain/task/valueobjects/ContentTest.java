package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.ContentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContentTest {

    @Test
    void it_should_create_content_when_valid() {
        String validValue = "Some valid content";
        Content content = new Content(validValue);
        assertEquals(validValue, content.value());
    }

    @Test
    void it_should_throw_exception_when_content_is_null() {
        assertThrows(ContentException.Empty.class, () -> new Content(null));
    }

    @Test
    void it_should_throw_exception_when_content_is_blank() {
        assertThrows(ContentException.Empty.class, () -> new Content("   "));
    }

    @Test
    void it_should_throw_exception_when_content_is_empty() {
        assertThrows(ContentException.Empty.class, () -> new Content(""));
    }

    @Test
    void it_should_throw_exception_when_content_exceeds_limit() {
        String longContent = "a".repeat(50_001);
        assertThrows(ContentException.TooLong.class, () -> new Content(longContent));
    }

    @Test
    void it_should_accept_content_at_exact_limit() {
        String limitContent = "a".repeat(50_000);
        Content content = new Content(limitContent);
        assertEquals(limitContent, content.value());
    }
}
