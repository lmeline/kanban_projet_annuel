package fr.esgi.fx.kanban.domain.user.valueobjects;

public record Email(String value) {

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email vide");
        }
        if (!value.contains("@")) {
            throw new IllegalArgumentException("Email invalide : " + value);
        }
        if (!value.split("@")[1].contains(".")) {
            throw new IllegalArgumentException("Email invalide : " + value);
        }
        value = value.strip().toLowerCase();
    }
}


