package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UserNameTest {

    @ParameterizedTest
    @ValueSource(strings = {"jean.dupont", "42cool", "a_b-c", "valid_User"})
    @DisplayName("Should create UserName with valid formats")
    void shouldCreateUserNameWithValidFormats(String valid) {
        UserName userName = UserName.fromString(valid);
        assertEquals(valid, userName.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw Empty for empty or blank username")
    void shouldThrowEmptyForEmptyUsername(String empty) {
        assertThrows(UserNameException.Empty.class, () -> UserName.fromString(empty));
    }

    @Test
    @DisplayName("Should throw Empty for null username")
    void shouldThrowEmptyForNullUsername() {
        assertThrows(UserNameException.Empty.class, () -> UserName.fromString(null));
    }

    @Test
    @DisplayName("Should throw TooShort for username < 3 chars")
    void shouldThrowTooShort() {
        assertThrows(UserNameException.TooShort.class, () -> UserName.fromString("ab"));
    }

    @Test
    @DisplayName("Should throw TooLong for username > 20 chars")
    void shouldThrowTooLong() {
        assertThrows(UserNameException.TooLong.class, () -> UserName.fromString("a".repeat(21)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"jean@dupont", "nico😎", "José", "user space"})
    @DisplayName("Should throw InvalidFormat for invalid characters")
    void shouldThrowInvalidFormat(String invalid) {
        assertThrows(UserNameException.InvalidFormat.class, () -> UserName.fromString(invalid));
    }

    @ParameterizedTest
    @ValueSource(strings = {"_bob", ".foo", "-x42"})
    @DisplayName("Should throw MustStartWithAlphaNumeric if starts with special char")
    void shouldThrowMustStartWithAlphaNumeric(String invalid) {
        assertThrows(UserNameException.MustStartWithAlphaNumeric.class, () -> UserName.fromString(invalid));
    }
}
