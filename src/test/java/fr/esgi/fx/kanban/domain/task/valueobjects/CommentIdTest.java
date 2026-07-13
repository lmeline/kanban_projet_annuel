package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommentId Value Object Unit Tests")
class CommentIdTest {

    @Test
    @DisplayName("Should create CommentId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        CommentId id = CommentId.fromUuid(uuid);
        assertEquals(uuid, id.value());
    }

    @Test
    @DisplayName("Should create CommentId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        CommentId id = CommentId.fromString(uuidString);
        assertEquals(uuidString, id.value().toString());
    }

    @Test
    @DisplayName("Should generate random CommentId")
    void shouldGenerateRandomCommentId() {
        CommentId id1 = CommentId.generate();
        CommentId id2 = CommentId.generate();
        assertNotNull(id1.value());
        assertNotNull(id2.value());
        assertNotEquals(id1, id2);
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new CommentId(null));
    }

    @Test
    @DisplayName("Should throw Invalid when invalid string UUID provided")
    void shouldThrowInvalidForInvalidString() {
        assertThrows(IdentifierException.Invalid.class, () -> CommentId.fromString("not-a-uuid"));
    }

    @Test
    @DisplayName("Should print standard UUID string in toString")
    void shouldToString() {
        UUID uuid = UUID.randomUUID();
        CommentId id = CommentId.fromUuid(uuid);
        assertEquals(uuid.toString(), id.toString());
    }
}
