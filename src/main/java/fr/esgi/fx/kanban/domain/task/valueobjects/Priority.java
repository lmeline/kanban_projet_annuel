package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.PriorityException;

/**
 * Discrete severity / importance level of a {@link fr.esgi.fx.kanban.domain.task.Task}.
 * Persisted as its enum name; case-insensitive parsing at the boundary.
 */
public enum Priority {
    LOW, MEDIUM, HIGH;

    public static Priority fromString(String value) {
        if (value == null || value.isBlank()) throw new PriorityException.Empty();
        try {
            return Priority.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new PriorityException.Invalid(value);
        }
    }
}
