package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.FileNameException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileNameTest {

    @Test
    void it_should_create_from_valid_string() {
        String validName = "document.pdf";
        FileName fileName = FileName.fromString(validName);
        assertEquals(validName, fileName.value());
    }

    @Test
    void it_should_throw_on_null_or_blank() {
        assertThrows(FileNameException.Empty.class, () -> FileName.fromString(null));
        assertThrows(FileNameException.Empty.class, () -> FileName.fromString("  "));
    }

    @Test
    void it_should_throw_on_too_long() {
        String longName = "a".repeat(256);
        assertThrows(FileNameException.TooLong.class, () -> FileName.fromString(longName));
    }
}
