package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.FilepathException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FilepathTest {

    @Test
    void it_should_create_from_valid_string() {
        String validPath = "uploads/2026/06/04/file.uuid";
        Filepath filepath = Filepath.fromString(validPath);
        assertEquals(validPath, filepath.value());
    }

    @Test
    void it_should_throw_on_null_or_blank() {
        assertThrows(FilepathException.Empty.class, () -> Filepath.fromString(null));
        assertThrows(FilepathException.Empty.class, () -> Filepath.fromString(""));
    }
}
