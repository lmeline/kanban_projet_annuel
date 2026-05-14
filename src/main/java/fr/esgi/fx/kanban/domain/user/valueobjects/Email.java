package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;

import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    public Email {
        if (value == null || value.isBlank()) {
            throw new EmailException.InvalidFormat();
        }
        if (!EMAIL_PATTERN.matcher(value.strip()).matches()) {
            throw new EmailException.InvalidFormat();
        }
        value = value.strip().toLowerCase();
    }

    public static Email fromString(String value) {
        return new Email(value);
    }
}


