package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.UserException;

public record Email(String value) {

    public Email {
        if (value == null || value.isBlank()) {
            throw new UserException.InvalidEmailFormat();
        }
        if (!value.contains("@")) {
            throw new UserException.InvalidEmailFormat();
        }
        if (!value.split("@")[1].contains(".")) {
            throw new UserException.InvalidEmailFormat();
        }
        value = value.strip().toLowerCase();
    }
}


