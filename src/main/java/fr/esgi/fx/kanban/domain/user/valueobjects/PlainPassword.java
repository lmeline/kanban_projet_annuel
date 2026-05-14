package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;

public record PlainPassword(String value) {

    public PlainPassword {
        if (value.isEmpty()) {
            throw new PasswordException.Empty();
        }
    }

    public static PlainPassword fromString(String value) {
        return new PlainPassword(value);
    }
}
