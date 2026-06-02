package fr.esgi.fx.kanban.presentation.shared.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CsrfTokenServiceTest {

    private final CsrfTokenService service = new CsrfTokenService();

    @Test
    @DisplayName("generate() should return a non-empty, URL-safe token")
    void shouldGenerateToken() {
        String token = service.generate();
        assertNotNull(token);
        assertFalse(token.isEmpty());
        // Base64 URL-safe (no +, /, =)
        assertFalse(token.contains("+"));
        assertFalse(token.contains("/"));
        assertFalse(token.contains("="));
    }

    @Test
    @DisplayName("Subsequent generate() calls should return different tokens")
    void shouldGenerateDifferentTokens() {
        String token1 = service.generate();
        String token2 = service.generate();
        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("matches() should return true for identical tokens")
    void shouldMatchIdentical() {
        String token = service.generate();
        assertTrue(service.matches(token, token));
    }

    @Test
    @DisplayName("matches() should return false for different tokens")
    void shouldNotMatchDifferent() {
        String token1 = service.generate();
        String token2 = service.generate();
        assertFalse(service.matches(token1, token2));
    }

    @Test
    @DisplayName("matches() should return false if any token is null")
    void shouldNotMatchNull() {
        String token = service.generate();
        assertFalse(service.matches(null, token));
        assertFalse(service.matches(token, null));
        assertFalse(service.matches(null, null));
    }
}
