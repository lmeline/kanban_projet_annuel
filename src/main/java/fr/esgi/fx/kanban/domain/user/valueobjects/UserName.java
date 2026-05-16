package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;

import java.util.regex.Pattern;

/**
 * Validated username.
 * Enforces presence, length, and charset policies.
 *
 * @param value The username string.
 */
public record UserName(String value) {

    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 20;
    private static final Pattern ALLOWED_CHARSET = Pattern.compile("^[a-zA-Z0-9_.-]+$");
    private static final Pattern STARTS_ALPHANUMERIC = Pattern.compile("^[a-zA-Z0-9].*");

    /**
     * Validates username constraints.
     *
     * @param value The raw username string.
     * @throws UserNameException.Empty if the value is null or blank.
     * @throws UserNameException.TooShort if the value is shorter than 3 characters.
     * @throws UserNameException.TooLong if the value exceeds 20 characters.
     * @throws UserNameException.InvalidFormat if the value contains characters other than letters, digits, '_', '.', or '-'.
     * @throws UserNameException.MustStartWithAlphaNumeric if the value does not start with a letter or digit.
     */
    public UserName {
        if (value == null || value.isBlank()) {
            throw new UserNameException.Empty();
        }
        if (value.length() < MIN_LENGTH) {
            throw new UserNameException.TooShort();
        }
        if (value.length() > MAX_LENGTH) {
            throw new UserNameException.TooLong();
        }
        if (!ALLOWED_CHARSET.matcher(value).matches()) {
            throw new UserNameException.InvalidFormat();
        }
        if (!STARTS_ALPHANUMERIC.matcher(value).matches()) {
            throw new UserNameException.MustStartWithAlphaNumeric();
        }
    }

    /**
     * Factory method to create a UserName instance from a string.
     *
     * @param value The string to validate.
     * @return A new valid UserName instance.
     */
    public static UserName fromString(String value) {
        return new UserName(value);
    }
}
