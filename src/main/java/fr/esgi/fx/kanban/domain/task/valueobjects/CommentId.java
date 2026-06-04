package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.task.Comment} entity.
 */
public record CommentId(UUID value) {
    public CommentId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static CommentId fromUuid(UUID value) { return new CommentId(value); }
    public static CommentId fromString(String value) { return new CommentId(Identifiers.parseString(value)); }
    public static CommentId generate() { return new CommentId(Identifiers.generate()); }

    @Override
    public String toString() { return value.toString(); }
}
