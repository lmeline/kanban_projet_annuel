package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;

/**
 * Unvalidated password string used for authentication or comparison.
 * Unlike RawPassword, it does not enforce complexity as it represents
 * what the user typed (which might be an old, simpler password).
 *
 * @param value The password string.
 */
public record PlainPassword(String value) {

    /**
     * Minimal validation to ensure the password is not empty.
     * 
     * @param value The password string.
     * @throws PasswordException.Empty if the value is empty.
     */
    public PlainPassword {
        if (value.isEmpty()) {
            throw new PasswordException.Empty();
        }
    }

    /**
     * Factory method to create a PlainPassword instance.
     * 
     * @param value The string to wrap.
     * @return A PlainPassword instance.
     */
    public static PlainPassword fromString(String value) {
        return new PlainPassword(value);
    }
}
