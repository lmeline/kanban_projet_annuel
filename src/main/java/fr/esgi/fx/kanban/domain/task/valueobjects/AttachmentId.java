package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of an {@link fr.esgi.fx.kanban.domain.task.Attachment} entity.
 */
public record AttachmentId(UUID value) {
    public AttachmentId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static AttachmentId fromUuid(UUID value) { return new AttachmentId(value); }
    public static AttachmentId fromString(String value) { return new AttachmentId(Identifiers.parseString(value)); }
    public static AttachmentId generate() { return new AttachmentId(Identifiers.generate()); }

    @Override
    public String toString() { return value.toString(); }
}
