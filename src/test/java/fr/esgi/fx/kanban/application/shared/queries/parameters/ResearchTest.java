package fr.esgi.fx.kanban.application.shared.queries.parameters;

import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Research Parameter Unit Tests")
class ResearchTest {

    @Test
    @DisplayName("Should create Research with valid trimmed string")
    void shouldCreateResearch() {
        Research research = Research.fromString("  test query  ");
        assertEquals("test query", research.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw QueryParameterException when value is empty or blank")
    void shouldThrowWhenEmptyOrBlank(String value) {
        assertThrows(QueryParameterException.class, () -> Research.fromString(value));
    }

    @Test
    @DisplayName("Should throw QueryParameterException when value is null")
    void shouldThrowWhenNull() {
        assertThrows(QueryParameterException.class, () -> Research.fromString(null));
    }
}
