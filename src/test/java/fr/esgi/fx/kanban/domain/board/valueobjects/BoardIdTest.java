package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BoardId Value Object Unit Tests")
class BoardIdTest {

    @Test
    @DisplayName("Should create BoardId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        BoardId boardId = BoardId.fromUuid(uuid);
        assertEquals(uuid, boardId.value());
    }

    @Test
    @DisplayName("Should create BoardId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        BoardId boardId = BoardId.fromString(uuidString);
        assertEquals(uuidString, boardId.value().toString());
    }

    @Test
    @DisplayName("Should generate a random BoardId")
    void shouldGenerateRandomBoardId() {
        BoardId boardId1 = BoardId.generate();
        BoardId boardId2 = BoardId.generate();
        assertNotNull(boardId1.value());
        assertNotNull(boardId2.value());
        assertNotEquals(boardId1.value(), boardId2.value());
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new BoardId(null));
    }

    @Test
    @DisplayName("Should throw InvalidFormat for invalid UUID string")
    void shouldThrowInvalidFormatForInvalidString() {
        assertThrows(IdentifierException.InvalidFormat.class, () -> BoardId.fromString("not-a-uuid"));
    }

    @Test
    @DisplayName("Should convert to string representation")
    void shouldConvertToString() {
        UUID uuid = UUID.randomUUID();
        BoardId boardId = BoardId.fromUuid(uuid);
        assertEquals(uuid.toString(), boardId.toString());
    }
}