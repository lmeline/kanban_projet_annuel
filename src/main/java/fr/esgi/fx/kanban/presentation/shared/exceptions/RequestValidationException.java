package fr.esgi.fx.kanban.presentation.shared.exceptions;

import java.util.Map;

public class RequestValidationException extends RuntimeException {
    private final Map<String, String> errors;

    public RequestValidationException(String message) {
        super(message);
        this.errors = Map.of();
    }

    public RequestValidationException(Map<String, String> errors) {
        super("Validation failed");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public boolean hasFieldErrors() {
        return !errors.isEmpty();
    }
}
