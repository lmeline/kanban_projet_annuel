package fr.esgi.fx.kanban.domain.user.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;

/**
 * Port for password security operations.
 * Isolates the domain from specific hashing algorithms and implementations.
 */
public interface PasswordHasher {
    /**
     * Transforms a raw password into a secure hash.
     * 
     * @param password The raw password to hash.
     * @return The hashed representation.
     */
    HashedPassword hash(RawPassword password);

    /**
     * Verifies if a raw password matches a stored hash.
     * 
     * @param raw    The raw password provided.
     * @param hashed The stored hashed password.
     * @return true if they match, false otherwise.
     */
    boolean matches(RawPassword raw, HashedPassword hashed);

    /**
     * Verifies if a plain password matches a stored hash.
     * 
     * @param plain  The unvalidated password string.
     * @param hashed The stored hashed password.
     * @return true if they match, false otherwise.
     */
    boolean matches(PlainPassword plain, HashedPassword hashed);
}
