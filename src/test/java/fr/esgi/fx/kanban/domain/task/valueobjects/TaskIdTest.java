package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TaskId Value Object Unit Tests")
class TaskIdTest {

    @Test
    @DisplayName("Should create TaskId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        TaskId id = TaskId.fromUuid(uuid);
        assertEquals(uuid, id.value());
    }

    @Test
    @DisplayName("Should create TaskId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        TaskId id = TaskId.fromString(uuidString);
        assertEquals(uuidString, id.value().toString());
    }

    @Test
    @DisplayName("Should generate random TaskId")
    void shouldGenerateRandomTaskId() {
        TaskId id1 = TaskId.generate();
        TaskId id2 = TaskId.generate();
        assertNotNull(id1.value());
        assertNotNull(id2.value());
        assertNotEquals(id1, id2);
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new TaskId(null));
    }

    @Test
    @DisplayName("Should throw Invalid when invalid string UUID provided")
    void shouldThrowInvalidForInvalidString() {
        assertThrows(IdentifierException.Invalid.class, () -> TaskId.fromString("not-a-uuid"));
    }

    @Test
    @DisplayName("Should print standard UUID string in toString")
    void shouldToString() {
        UUID uuid = UUID.randomUUID();
        TaskId id = TaskId.fromUuid(uuid);
        assertEquals(uuid.toString(), id.toString());
    }
}
