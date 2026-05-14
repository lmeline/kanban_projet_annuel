package fr.esgi.fx.kanban.domain.user.valueobjects;

/**
 * Hashed representation of a password.
 * This value is safe to persist and should never be decrypted.
 *
 * @param value The hashed string.
 */
public record HashedPassword(String value) {
    /**
     * Factory method to create a HashedPassword instance from a stored string.
     * 
     * @param value The hash string from the database.
     * @return A HashedPassword instance.
     */
    public static HashedPassword fromString(String value) {
        return new HashedPassword(value);
    }
}
