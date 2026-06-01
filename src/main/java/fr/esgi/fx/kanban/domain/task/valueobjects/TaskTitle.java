package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.TaskTitleException;

/**
 * Validated display title of a {@link fr.esgi.fx.kanban.domain.task.Task}.
 * Refuses null, blank and overly long values at construction time.
 */
public record TaskTitle(String value) {

    private static final int LIMIT = 80;

    public TaskTitle {
        if (value == null || value.isBlank()) throw new TaskTitleException.Empty();
        if (value.length() > LIMIT) throw new TaskTitleException.TooLong(LIMIT);
    }

    public static TaskTitle fromString(String value) { return new TaskTitle(value); }
}
