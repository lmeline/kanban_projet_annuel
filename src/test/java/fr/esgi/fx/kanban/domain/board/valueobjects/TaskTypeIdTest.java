package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TaskTypeId Value Object Unit Tests")
class TaskTypeIdTest {

    @Test
    @DisplayName("Should create TaskTypeId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        TaskTypeId taskTypeId = TaskTypeId.fromUuid(uuid);
        assertEquals(uuid, taskTypeId.value());
    }

    @Test
    @DisplayName("Should create TaskTypeId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        TaskTypeId taskTypeId = TaskTypeId.fromString(uuidString);
        assertEquals(uuidString, taskTypeId.value().toString());
    }

    @Test
    @DisplayName("Should generate a random TaskTypeId")
    void shouldGenerateRandomTaskTypeId() {
        TaskTypeId taskTypeId1 = TaskTypeId.generate();
        TaskTypeId taskTypeId2 = TaskTypeId.generate();
        assertNotNull(taskTypeId1.value());
        assertNotNull(taskTypeId2.value());
        assertNotEquals(taskTypeId1.value(), taskTypeId2.value());
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new TaskTypeId(null));
    }

    @Test
    @DisplayName("Should throw InvalidFormat for invalid UUID string")
    void shouldThrowInvalidFormatForInvalidString() {
        assertThrows(IdentifierException.InvalidFormat.class, () -> TaskTypeId.fromString("not-a-uuid"));
    }

    @Test
    @DisplayName("Should convert to string representation")
    void shouldConvertToString() {
        UUID uuid = UUID.randomUUID();
        TaskTypeId taskTypeId = TaskTypeId.fromUuid(uuid);
        assertEquals(uuid.toString(), taskTypeId.toString());
    }
}