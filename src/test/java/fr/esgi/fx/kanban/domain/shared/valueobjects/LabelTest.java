package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Label Value Object Unit Tests")
class LabelTest {

    @ParameterizedTest
    @ValueSource(strings = {"To Do", "Doing-Tasks", "Done_123", "Task"})
    @DisplayName("Should create Label for valid formats")
    void shouldCreateLabelForValid(String text) {
        Label label = Label.fromString(text);
        assertEquals(text.trim(), label.value());
    }

    @Test
    @DisplayName("Should throw Empty for null label")
    void shouldThrowEmptyForNull() {
        assertThrows(LabelException.Empty.class, () -> Label.fromString(null));
    }

    @Test
    @DisplayName("Should throw TooShort for label length < 2")
    void shouldThrowTooShort() {
        assertThrows(LabelException.TooShort.class, () -> Label.fromString("A"));
    }

    @Test
    @DisplayName("Should throw TooLong for label length > 20")
    void shouldThrowTooLong() {
        assertThrows(LabelException.TooLong.class, () -> Label.fromString("a".repeat(21)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"To@Do", "Done!", "Doing#", "Task$"})
    @DisplayName("Should throw InvalidFormat for invalid characters")
    void shouldThrowInvalidFormat(String invalid) {
        assertThrows(LabelException.InvalidFormat.class, () -> Label.fromString(invalid));
    }

    @Test
    @DisplayName("Should compare labels case-insensitively")
    void shouldCompareCaseInsensitive() {
        Label l1 = Label.fromString("To Do");
        Label l2 = Label.fromString("to do");
        Label l3 = Label.fromString("TO DO");

        assertEquals(l1, l2);
        assertEquals(l1, l3);
        assertEquals(l1.hashCode(), l2.hashCode());
        assertEquals(l1.hashCode(), l3.hashCode());
    }

    @Test
    @DisplayName("Should not equal different labels")
    void shouldNotEqualDifferentLabels() {
        Label l1 = Label.fromString("To Do");
        Label l2 = Label.fromString("Doing");

        assertNotEquals(l1, l2);
        assertNotEquals(l1, null);
        assertNotEquals(l1, "not a label");
    }
}
