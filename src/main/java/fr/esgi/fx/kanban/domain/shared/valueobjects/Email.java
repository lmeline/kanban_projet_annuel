package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.EmailException;
import java.util.regex.Pattern;

/**
 * Validated email address.
 * Enforces format consistency and lowercases the value.
 *
 * @param value The normalized email string.
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    /**
     * Validates and normalizes the email address.
     *
     * @param value The raw email string.
     * @throws EmailException.InvalidFormat if the format is incorrect or value is blank.
     */
    public Email {
        if (value == null || value.isBlank()) {
            throw new EmailException.InvalidFormat();
        }
        if (!EMAIL_PATTERN.matcher(value.strip()).matches()) {
            throw new EmailException.InvalidFormat();
        }
        value = value.strip().toLowerCase();
    }

    /**
     * Factory method to create an Email instance from a string.
     *
     * @param value The string to validate.
     * @return A new valid Email instance.
     */
    public static Email fromString(String value) {
        return new Email(value);
    }
}
