package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.EmailException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    @DisplayName("Should create Email with valid format")
    void shouldCreateEmailWithValidFormat() {
        Email email = Email.fromString("foo@bar.com");
        assertEquals("foo@bar.com", email.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "sans-arobase.com", "@missing-local.com", "missing-domain@", "multiple@@arobase.com"})
    @DisplayName("Should throw InvalidFormat for invalid emails")
    void shouldThrowInvalidFormatForInvalidEmails(String invalidEmail) {
        assertThrows(EmailException.InvalidFormat.class, () -> Email.fromString(invalidEmail));
    }

    @Test
    @DisplayName("Should throw InvalidFormat for null email")
    void shouldThrowInvalidFormatForNullEmail() {
        assertThrows(EmailException.InvalidFormat.class, () -> Email.fromString(null));
    }

    @Test
    @DisplayName("Should strip and lowercase the email value")
    void shouldStripAndLowercaseEmail() {
        Email email = Email.fromString("  FOO@BAR.COM  ");
        assertEquals("foo@bar.com", email.value());
    }
}
