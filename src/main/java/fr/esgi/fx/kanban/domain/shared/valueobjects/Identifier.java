package fr.esgi.fx.kanban.domain.shared.valueobjects;

import com.github.f4b6a3.tsid.Tsid;
import com.github.f4b6a3.tsid.TsidCreator;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;

/**
 * Shared Value Object serving as a universal technical identifier based on TSIDs (Time-Sorted IDs).
 * <p>
 * This class encapsulates the external library to safeguard the domain model and ensures that
 * no identifier can ever exist in an invalid state (null or equal to zero).
 * </p>
 *
 * @param value The internal {@link Tsid} instance managed by the Fábio Lima library.
 */
public record Identifier(Tsid value) {

    /**
     * Compact constructor acting as the domain integrity guardian.
     * Ensures that the encapsulated TSID is neither null nor equal to 0.
     *
     * @throws IdentifierException.NullValue if the value is missing or invalid (0L).
     */
    public Identifier {
        if (value == null || value.toLong() == 0L) {
            throw new IdentifierException.NullValue();
        }
    }

    /**
     * Factory Method to generate a brand new, unique, time-sorted identifier.
     * Safe for distributed environments to prevent key collisions.
     *
     * @return A new {@link Identifier} instance.
     */
    public static Identifier generate() {
        return new Identifier(TsidCreator.getTsid());
    }

    /**
     * Reconstructs an existing identifier from its numerical representation (Long),
     * typically used when loading data from a database or infrastructure payload.
     *
     * @param value The numerical value of the identifier.
     * @return A matching {@link Identifier} instance.
     * @throws IdentifierException.NullValue if the provided value is null.
     */
    public static Identifier fromLong(Long value) {
        if (value == null) {
            throw new IdentifierException.NullValue();
        }
        return new Identifier(Tsid.from(value));
    }

    /**
     * Extracts the raw numerical value of the identifier, ideal for storage
     * in relational databases (BIGINT / long columns).
     *
     * @return The identifier as a primitive {@code long}.
     */
    public long toLong() {
        return value.toLong();
    }


    /**
     * Parses a string representation of an identifier. Accepts either a 13-char
     * Crockford base32 string (canonical form) or a decimal Long representation
     * (legacy / transitional). Useful for tolerating both formats during the
     * migration phase or when consuming nested ids from JSON views.
     *
     * @param value A base32 or decimal-Long encoded String.
     * @return A matching {@link Identifier} instance.
     * @throws IdentifierException.NullValue if {@code value} is null or blank.
     * @throws IdentifierException.Invalid   if {@code value} matches neither format.
     */
    public static Identifier fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IdentifierException.NullValue();
        }
        try {
            return new Identifier(Tsid.from(value));
        } catch (IllegalArgumentException e) {
            try {
                return new Identifier(Tsid.from(Long.parseLong(value)));
            } catch (NumberFormatException ignored) {
                throw new IdentifierException.Invalid(value);
            }
        }
    }

    /**
     * Returns the textual representation of the identifier (Useful for debug purposes
     * @return The Base32 encoded string.
     */
    @Override
    public String toString() {
        return value.toString();
    }
}
