package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.FilepathException;

/**
 * Opaque storage path of an {@link fr.esgi.fx.kanban.domain.task.Attachment}.
 * Produced by the attachment storage adapter (typically a UUID-based filename
 * under an uploads directory) and persisted alongside the attachment row.
 *
 * <p>The domain treats it as an opaque, validated string: the only invariant is
 * non-emptiness. Its shape is the adapter's concern (filesystem path, S3 key,
 * etc.).</p>
 */
public record Filepath(String value) {

    public Filepath {
        if (value == null || value.isBlank()) throw new FilepathException.Empty();
    }

    public static Filepath fromString(String value) { return new Filepath(value); }
}
