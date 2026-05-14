package fr.esgi.fx.kanban.domain.user.valueobjects;

import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;

public record UserName(String value) {

    public UserName {
        if (value == null || value.isBlank()) {
            throw new UserNameException.Empty();
        }
        if (value.length() > 20) {
            throw new UserNameException.TooLong();
        }
    }

    public static UserName fromString(String value) {
        return new UserName(value);
    }
}
