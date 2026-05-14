package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;

/**
 * Validated username.
 * Enforces presence and length constraints.
 *
 * @param value The username string.
 */
public record UserName(String value) {

    /**
     * Validates username constraints.
     * 
     * @param value The raw username string.
     * @throws UserNameException.Empty if the value is null or blank.
     * @throws UserNameException.TooLong if the value exceeds 20 characters.
     */
    public UserName {
        if (value == null || value.isBlank()) {
            throw new UserNameException.Empty();
        }
        if (value.length() > 20) {
            throw new UserNameException.TooLong();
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
