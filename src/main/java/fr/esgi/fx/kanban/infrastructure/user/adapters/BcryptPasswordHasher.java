package fr.esgi.fx.kanban.infrastructure.user.adapters;

import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Implementation of PasswordHasher using the BCrypt hashing algorithm.
 * BCrypt is a key-stretching algorithm that includes a salt to protect against rainbow table attacks.
 */
public class BcryptPasswordHasher implements PasswordHasher {

    /**
     * Hashes a raw password using BCrypt with a default cost factor (12).
     * 
     * @param password The raw password to hash.
     * @return A new HashedPassword instance containing the secure hash.
     */
    @Override
    public HashedPassword hash(RawPassword password) {
        String hashed = BCrypt.hashpw(password.value(), BCrypt.gensalt(12));
        return new HashedPassword(hashed);
    }

    /**
     * Checks if a raw password matches a BCrypt hash.
     * 
     * @param raw    The raw password to check.
     * @param hashed The stored BCrypt hash.
     * @return true if the password is valid, false otherwise.
     */
    @Override
    public boolean matches(RawPassword raw, HashedPassword hashed) {
        return BCrypt.checkpw(raw.value(), hashed.value());
    }

    /**
     * Checks if a plain password string matches a BCrypt hash.
     * 
     * @param plain  The unvalidated password string.
     * @param hashed The stored BCrypt hash.
     * @return true if the password is valid, false otherwise.
     */
    @Override
    public boolean matches(PlainPassword plain, HashedPassword hashed) {
        return BCrypt.checkpw(plain.value(), hashed.value());
    }
}
