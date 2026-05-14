package fr.esgi.fx.kanban.domain.user.valueobjects;

/**
 * Strongly typed unique identifier for a User.
 * Ensures type safety across the domain and application layers.
 *
 * @param value The numerical ID.
 */
public record UserId(Long value) {
    /**
     * Factory method to create a UserId from a Long.
     * 
     * @param value The numerical value.
     * @return A UserId instance.
     */
    public static UserId fromLong(Long value) {
        return new UserId(value);
    }
}
