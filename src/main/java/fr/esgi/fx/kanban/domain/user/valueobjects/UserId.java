package fr.esgi.fx.kanban.domain.user.valueobjects;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;

/**
 * Strongly typed unique identifier for a User.
 * Ensures type safety across the domain and application layers.
 *
 * @param value The wrapped {@link Identifier}.
 */
public record UserId(Identifier value) {
    /**
     * Reconstructs a UserId from its persisted Long representation.
     * Null/zero validation is delegated to {@link Identifier}.
     *
     * @param value The numerical value.
     * @return A UserId instance.
     */
    public static UserId fromLong(Long value) {
        return new UserId(Identifier.fromLong(value));
    }

    /**
     * Factory Method to generate a brand new UserId.
     * @return a UserId instance.
     */
    public static UserId generate() {
        return new UserId(Identifier.generate());
    }

    /**
     * Convenience shortcut to extract the raw numerical value
     */
    public long toLong() {
        return value.toLong();
    }
}
