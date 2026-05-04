package fr.esgi.fx.kanban.domain.user.valueobjects;

import java.util.regex.Pattern;

public record RawPassword(String value) {
    public RawPassword {
        Pattern HAS_UPPER = Pattern.compile("[A-Z]");
        Pattern HAS_LOWER = Pattern.compile("[a-z]");
        Pattern HAS_DIGIT = Pattern.compile("[0-9]");
        Pattern HAS_SPECIAL = Pattern.compile("[^a-zA-Z0-9]");

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Mot de passe vide");
        }
        if (value.length() < 8) {
            throw new IllegalArgumentException("8 caractères minimum");
        }
        if (!HAS_UPPER.matcher(value).find()) {
            throw new IllegalArgumentException("Au moins une majuscule requise");
        }
        if (!HAS_LOWER.matcher(value).find()) {
            throw new IllegalArgumentException("Au moins une minuscule requise");
        }
        if (!HAS_DIGIT.matcher(value).find()) {
            throw new IllegalArgumentException("Au moins un chiffre requis");
        }
        if (!HAS_SPECIAL.matcher(value).find()) {
            throw new IllegalArgumentException("Au moins un caractère spécial requis");
        }
    }
}
