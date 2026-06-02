package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ColumnId Value Object Unit Tests")
class ColumnIdTest {

    @Test
    @DisplayName("Should create ColumnId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        ColumnId columnId = ColumnId.fromUuid(uuid);
        assertEquals(uuid, columnId.value());
    }

    @Test
    @DisplayName("Should create ColumnId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        ColumnId columnId = ColumnId.fromString(uuidString);
        assertEquals(uuidString, columnId.value().toString());
    }

    @Test
    @DisplayName("Should generate a random ColumnId")
    void shouldGenerateRandomColumnId() {
        ColumnId columnId1 = ColumnId.generate();
        ColumnId columnId2 = ColumnId.generate();
        assertNotNull(columnId1.value());
        assertNotNull(columnId2.value());
        assertNotEquals(columnId1.value(), columnId2.value());
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new ColumnId(null));
    }

    @Test
    @DisplayName("Should throw InvalidFormat for invalid UUID string")
    void shouldThrowInvalidFormatForInvalidString() {
        assertThrows(IdentifierException.InvalidFormat.class, () -> ColumnId.fromString("invalid-uuid"));
    }

    @Test
    @DisplayName("Should convert to string representation")
    void shouldConvertToString() {
        UUID uuid = UUID.randomUUID();
        ColumnId columnId = ColumnId.fromUuid(uuid);
        assertEquals(uuid.toString(), columnId.toString());
    }
}