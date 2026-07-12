package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PlainPassword Value Object Unit Tests")
class PlainPasswordTest {

    @Test
    @DisplayName("Should create PlainPassword from valid non-empty string")
    void shouldCreateFromValidString() {
        String input = "simple123";
        PlainPassword plainPassword = PlainPassword.fromString(input);
        assertEquals(input, plainPassword.value());
    }

    @Test
    @DisplayName("Should throw PasswordException.Empty for empty password")
    void shouldThrowEmptyForEmptyPassword() {
        assertThrows(PasswordException.Empty.class, () -> PlainPassword.fromString(""));
    }

    @Test
    @DisplayName("Should throw NullPointerException for null password")
    void shouldThrowNpeForNull() {
        assertThrows(NullPointerException.class, () -> PlainPassword.fromString(null));
    }

    @Test
    @DisplayName("Should support equality check")
    void shouldSupportEquality() {
        PlainPassword p1 = PlainPassword.fromString("abc");
        PlainPassword p2 = PlainPassword.fromString("abc");
        PlainPassword p3 = PlainPassword.fromString("xyz");

        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
        assertEquals(p1.hashCode(), p2.hashCode());
    }
}
