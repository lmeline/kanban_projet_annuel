package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.ContentException;

/**
 * Markdown description of a {@link fr.esgi.fx.kanban.domain.task.Task} or
 * {@link fr.esgi.fx.kanban.domain.task.Comment}. Refuses null and blank at construction
 * — the absence of content is modelled by not holding a Content at all (nullable on the
 * holder), not by an empty Content.
 */
public record Content(String value) {

    private static final int LIMIT = 50_000;

    public Content {
        if (value == null || value.isBlank()) throw new ContentException.Empty();
        if (value.length() > LIMIT) throw new ContentException.TooLong(LIMIT);
    }

    public static Content fromString(String value) { return new Content(value); }
}
