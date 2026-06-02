package fr.esgi.fx.kanban.domain.shared.utils;

import com.github.f4b6a3.uuid.UuidCreator;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

import java.util.UUID;

/**
 * Utility for generating and parsing the identifiers used by the typed ID value
 * objects ({@link fr.esgi.fx.kanban.domain.board.valueobjects.BoardId},
 * {@link fr.esgi.fx.kanban.domain.user.valueobjects.UserId}, etc.).
 * <p>
 * Centralises the dependency to the UUIDv7 generation library — swapping it later
 * (custom impl, another lib) requires changing only this file.
 */
public final class Identifiers {

    private Identifiers() {}

    /**
     * Generates a fresh, time-ordered UUIDv7.
     */
    public static UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }

    /**
     * Parses the canonical 36-char UUID string.
     *
     * @throws IdentifierException.NullValue if {@code value} is null or blank.
     * @throws IdentifierException.InvalidFormat if {@code value} is not a valid UUID.
     */
    public static UUID parseString(String value) {
        if (value == null || value.isBlank()) {
            throw new IdentifierException.NullValue();
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IdentifierException.InvalidFormat(value);
        }
    }
}
