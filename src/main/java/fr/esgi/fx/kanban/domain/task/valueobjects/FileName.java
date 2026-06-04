package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.task.exceptions.FileNameException;

/**
 * Original display name of an {@link fr.esgi.fx.kanban.domain.task.Attachment},
 * as chosen by the uploader on their machine (e.g. {@code "Spec produit.pdf"}).
 * Distinct from the storage path used by the attachment storage adapter — this value
 * exists solely for display.
 *
 * <p>The domain does not interpret or normalise the name; it only enforces that it is
 * present and within a reasonable length so the database column and the UI stay sane.</p>
 */
public record FileName(String value) {

    private static final int LIMIT = 255;

    public FileName {
        if (value == null || value.isBlank()) throw new FileNameException.Empty();
        if (value.length() > LIMIT) throw new FileNameException.TooLong(LIMIT);
    }

    public static FileName fromString(String value) { return new FileName(value); }
}
