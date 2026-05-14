package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;

import java.util.regex.Pattern;

public record RawPassword(String value) {

    private static final Pattern HAS_UPPER = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWER = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("[0-9]");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^a-zA-Z0-9]");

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

    public static RawPassword fromString(String value) {
        return new RawPassword(value);
    }
}
