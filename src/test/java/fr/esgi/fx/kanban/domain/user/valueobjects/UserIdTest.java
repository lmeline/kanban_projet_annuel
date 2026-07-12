package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserId Value Object Unit Tests")
class UserIdTest {

    @Test
    @DisplayName("Should create UserId from valid UUID")
    void shouldCreateFromUuid() {
        UUID uuid = UUID.randomUUID();
        UserId userId = UserId.fromUuid(uuid);
        assertEquals(uuid, userId.value());
    }

    @Test
    @DisplayName("Should create UserId from valid string UUID")
    void shouldCreateFromString() {
        String uuidString = UUID.randomUUID().toString();
        UserId userId = UserId.fromString(uuidString);
        assertEquals(uuidString, userId.value().toString());
    }

    @Test
    @DisplayName("Should generate random UserId")
    void shouldGenerateRandomUserId() {
        UserId id1 = UserId.generate();
        UserId id2 = UserId.generate();
        assertNotNull(id1.value());
        assertNotNull(id2.value());
        assertNotEquals(id1, id2);
    }

    @Test
    @DisplayName("Should throw NullValue when null UUID is provided")
    void shouldThrowNullValueForNullUuid() {
        assertThrows(IdentifierException.NullValue.class, () -> new UserId(null));
    }

    @Test
    @DisplayName("Should throw Invalid when invalid string UUID is provided")
    void shouldThrowInvalidForInvalidString() {
        assertThrows(IdentifierException.Invalid.class, () -> UserId.fromString("not-a-uuid"));
    }

    @Test
    @DisplayName("Should print standard UUID string in toString")
    void shouldToString() {
        UUID uuid = UUID.randomUUID();
        UserId userId = UserId.fromUuid(uuid);
        assertEquals(uuid.toString(), userId.toString());
    }
}
