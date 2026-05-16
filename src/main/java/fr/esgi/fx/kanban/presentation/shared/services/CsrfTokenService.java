package fr.esgi.fx.kanban.presentation.shared.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Generates and validates CSRF tokens used to mitigate cross-site request forgery.
 * Tokens are cryptographically random and compared in constant time to prevent timing attacks.
 */
public final class CsrfTokenService {

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a fresh random token, base64 url-safe encoded.
     *
     * @return The new token.
     */
    public String generate() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Compares two tokens in constant time.
     *
     * @param received Token from the incoming request.
     * @param expected Token stored in the user session.
     * @return true if both are non-null and bytewise equal.
     */
    public boolean matches(String received, String expected) {
        if (received == null || expected == null) return false;
        byte[] a = received.getBytes(StandardCharsets.UTF_8);
        byte[] b = expected.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }
}
