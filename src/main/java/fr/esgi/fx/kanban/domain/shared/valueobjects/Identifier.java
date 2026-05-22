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
     * Returns the textual representation of the identifier (Useful for debug purposes
     * @return The Base32 encoded string.
     */
    @Override
    public String toString() {
        return value.toString();
    }
}
