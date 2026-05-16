package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import java.util.regex.Pattern;

/**
 * Unhashed password used for input validation.
 * Enforces complexity and length policies.
 *
 * @param value The raw password string.
 */
public record RawPassword(String value) {

    private static final Pattern HAS_UPPER = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWER = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("[0-9]");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^a-zA-Z0-9]");

    /**
     * Validates password complexity according to security policies.
     * 
     * @param value The raw password string to validate.
     * @throws PasswordException if any policy is violated.
     */
    public RawPassword {
        if (value == null || value.isBlank()) {
            throw new PasswordException.Empty();
        }
        if (value.length() < 8) {
            throw new PasswordException.TooShort();
        }
        if (!HAS_UPPER.matcher(value).find()) {
            throw new PasswordException.MissingUpperCase();
        }
        if (!HAS_LOWER.matcher(value).find()) {
            throw new PasswordException.MissingLowerCase();
        }
        if (!HAS_DIGIT.matcher(value).find()) {
            throw new PasswordException.MissingDigit();
        }
        if (!HAS_SPECIAL.matcher(value).find()) {
            throw new PasswordException.MissingSpecialChar();
        }
    }

    /**
     * Factory method to create a RawPassword instance.
     * 
     * @param value The string to validate.
     * @return A valid RawPassword instance.
     */
    public static RawPassword fromString(String value) {
        return new RawPassword(value);
    }
}
