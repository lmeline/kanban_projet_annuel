package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RawPasswordTest {

    @Test
    @DisplayName("Should create RawPassword for valid password")
    void shouldCreateRawPassword() {
        String valid = "Abcdef1!";
        RawPassword raw = RawPassword.fromString(valid);
        assertEquals(valid, raw.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw Empty for empty password")
    void shouldThrowEmpty(String empty) {
        assertThrows(PasswordException.Empty.class, () -> RawPassword.fromString(empty));
    }

    @Test
    @DisplayName("Should throw Empty for null password")
    void shouldThrowNull() {
        assertThrows(PasswordException.Empty.class, () -> RawPassword.fromString(null));
    }

    @Test
    @DisplayName("Should throw TooShort for password < 8 chars")
    void shouldThrowTooShort() {
        assertThrows(PasswordException.TooShort.class, () -> RawPassword.fromString("Abc1!"));
    }

    @Test
    @DisplayName("Should throw MissingUpperCase")
    void shouldThrowMissingUpperCase() {
        assertThrows(PasswordException.MissingUpperCase.class, () -> RawPassword.fromString("abcdefg1!"));
    }

    @Test
    @DisplayName("Should throw MissingLowerCase")
    void shouldThrowMissingLowerCase() {
        assertThrows(PasswordException.MissingLowerCase.class, () -> RawPassword.fromString("ABCDEFG1!"));
    }

    @Test
    @DisplayName("Should throw MissingDigit")
    void shouldThrowMissingDigit() {
        assertThrows(PasswordException.MissingDigit.class, () -> RawPassword.fromString("Abcdefgh!"));
    }

    @Test
    @DisplayName("Should throw MissingSpecialChar")
    void shouldThrowMissingSpecialChar() {
        assertThrows(PasswordException.MissingSpecialChar.class, () -> RawPassword.fromString("Abcdefg1"));
    }
}
