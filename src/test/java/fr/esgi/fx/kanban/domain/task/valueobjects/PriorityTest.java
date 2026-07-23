package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.PriorityException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityTest {

    @Test
    void it_should_parse_valid_strings_case_insensitively() {
        assertEquals(Priority.LOW, Priority.fromString("low"));
        assertEquals(Priority.MEDIUM, Priority.fromString("MEDIUM"));
        assertEquals(Priority.HIGH, Priority.fromString("HiGh"));
    }

    @Test
    void it_should_trim_whitespace() {
        assertEquals(Priority.LOW, Priority.fromString("  low  "));
    }

    @Test
    void it_should_throw_on_null_or_blank() {
        assertThrows(PriorityException.Empty.class, () -> Priority.fromString(null));
        assertThrows(PriorityException.Empty.class, () -> Priority.fromString(""));
        assertThrows(PriorityException.Empty.class, () -> Priority.fromString("   "));
    }

    @Test
    void it_should_throw_on_invalid_string() {
        assertThrows(PriorityException.Invalid.class, () -> Priority.fromString("URGENT"));
    }
}
