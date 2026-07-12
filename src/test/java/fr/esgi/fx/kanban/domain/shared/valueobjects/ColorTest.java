package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Color Value Object Unit Tests")
class ColorTest {

    @ParameterizedTest
    @ValueSource(strings = {"#FFF", "#FFFFFF", "#12345678", "#abc", "#ff0000"})
    @DisplayName("Should create Color for valid Hex codes")
    void shouldCreateColorForValidHex(String hex) {
        Color color = Color.fromString(hex);
        assertEquals(hex.trim().toUpperCase(), color.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw Empty for empty or blank hex")
    void shouldThrowEmpty(String empty) {
        assertThrows(ColorException.Empty.class, () -> Color.fromString(empty));
    }

    @Test
    @DisplayName("Should throw Empty for null hex")
    void shouldThrowEmptyForNull() {
        assertThrows(ColorException.Empty.class, () -> Color.fromString(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"#FF", "#FFFF", "#FFFFF", "#FFFFFFF", "FFF", "#G00", "#FF00FFZ"})
    @DisplayName("Should throw InvalidColor for invalid Hex formats")
    void shouldThrowInvalidColor(String invalidHex) {
        assertThrows(ColorException.InvalidColor.class, () -> Color.fromString(invalidHex));
    }
}
