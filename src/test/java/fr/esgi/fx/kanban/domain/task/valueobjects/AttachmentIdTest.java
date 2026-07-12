package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AttachmentId Value Object Unit Tests")
class AttachmentIdTest {

    @Test
    @DisplayName("Should create AttachmentId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        AttachmentId id = AttachmentId.fromUuid(uuid);
        assertEquals(uuid, id.value());
    }

    @Test
    @DisplayName("Should create AttachmentId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        AttachmentId id = AttachmentId.fromString(uuidString);
        assertEquals(uuidString, id.value().toString());
    }

    @Test
    @DisplayName("Should generate random AttachmentId")
    void shouldGenerateRandomAttachmentId() {
        AttachmentId id1 = AttachmentId.generate();
        AttachmentId id2 = AttachmentId.generate();
        assertNotNull(id1.value());
        assertNotNull(id2.value());
        assertNotEquals(id1, id2);
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new AttachmentId(null));
    }

    @Test
    @DisplayName("Should throw Invalid when invalid string UUID provided")
    void shouldThrowInvalidForInvalidString() {
        assertThrows(IdentifierException.Invalid.class, () -> AttachmentId.fromString("not-a-uuid"));
    }

    @Test
    @DisplayName("Should print standard UUID string in toString")
    void shouldToString() {
        UUID uuid = UUID.randomUUID();
        AttachmentId id = AttachmentId.fromUuid(uuid);
        assertEquals(uuid.toString(), id.toString());
    }
}
