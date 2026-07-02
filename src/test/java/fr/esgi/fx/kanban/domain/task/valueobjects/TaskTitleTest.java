package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.TaskTitleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskTitleTest {

    @Test
    void it_should_create_from_valid_string() {
        String validTitle = "Do the laundry";
        TaskTitle title = TaskTitle.fromString(validTitle);
        assertEquals(validTitle, title.value());
    }

    @Test
    void it_should_throw_exception_when_null() {
        assertThrows(TaskTitleException.Empty.class, () -> TaskTitle.fromString(null));
    }

    @Test
    void it_should_throw_exception_when_blank() {
        assertThrows(TaskTitleException.Empty.class, () -> TaskTitle.fromString("   "));
    }

    @Test
    void it_should_throw_exception_when_too_long() {
        String longTitle = "a".repeat(81);
        assertThrows(TaskTitleException.TooLong.class, () -> TaskTitle.fromString(longTitle));
    }

    @Test
    void it_should_allow_exactly_limit_length() {
        String limitTitle = "a".repeat(80);
        TaskTitle title = TaskTitle.fromString(limitTitle);
        assertEquals(limitTitle, title.value());
    }
}
