package fr.esgi.fx.kanban.application.shared.queries.parameters;

import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;

public record Research(String value) {

    public Research {
        if (value == null || value.isBlank()) {
            throw new QueryParameterException("le paramètre `research` ne peut pas être vide");
        }
        value = value.trim();
    }

    public static Research fromString(String value) {
        return new Research(value);
    }
}
