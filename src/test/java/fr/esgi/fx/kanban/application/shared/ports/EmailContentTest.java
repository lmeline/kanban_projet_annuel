package fr.esgi.fx.kanban.application.shared.ports;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EmailContent Unit Tests")
class EmailContentTest {

    @Test
    @DisplayName("Should create EmailContent with valid parameters")
    void shouldCreateWithValidParams() {
        EmailContent content = new EmailContent("Subject", "<p>Body</p>");
        assertEquals("Subject", content.subject());
        assertEquals("<p>Body</p>", content.html());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw IllegalArgumentException when subject is blank")
    void shouldThrowWhenSubjectIsBlank(String invalidSubject) {
        assertThrows(IllegalArgumentException.class, () -> new EmailContent(invalidSubject, "<p>Body</p>"));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when subject is null")
    void shouldThrowWhenSubjectIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new EmailContent(null, "<p>Body</p>"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw IllegalArgumentException when html is blank")
    void shouldThrowWhenHtmlIsBlank(String invalidHtml) {
        assertThrows(IllegalArgumentException.class, () -> new EmailContent("Subject", invalidHtml));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when html is null")
    void shouldThrowWhenHtmlIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new EmailContent("Subject", null));
    }
}
