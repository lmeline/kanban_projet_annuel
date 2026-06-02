package fr.esgi.fx.kanban.domain.task;

import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.FileName;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.Objects;

/**
 * Attachment entity belonging to a {@link Task}.
 * Carries the storage path produced by the upload service, the original file name
 * (kept for display), and the identity of the uploader. Immutable after creation —
 * attachments are not edited, only added and removed.
 */
public final class Attachment {

    private final AttachmentId id;
    private final String filepath;
    private final FileName fileName;
    private final UserId uploadedById;

    private Attachment(AttachmentId id, String filepath, FileName fileName, UserId uploadedById) {
        this.id = Objects.requireNonNull(id, "id");
        this.filepath = Objects.requireNonNull(filepath, "filepath");
        this.fileName = Objects.requireNonNull(fileName, "fileName");
        this.uploadedById = Objects.requireNonNull(uploadedById, "uploadedById");
    }

    /**
     * Builds a brand new attachment. The identity is provided by the caller —
     * typically the application service that needs to know it upfront so the
     * storage adapter can derive a deterministic storage path from it.
     */
    public static Attachment create(AttachmentId id, String filepath, FileName fileName, UserId uploadedById) {
        return new Attachment(id, filepath, fileName, uploadedById);
    }

    /** Rehydrates a persisted attachment. */
    public static Attachment restore(AttachmentId id, String filepath, FileName fileName, UserId uploadedById) {
        return new Attachment(id, filepath, fileName, uploadedById);
    }

    public AttachmentId id() { return id; }
    public String filepath() { return filepath; }
    public FileName fileName() { return fileName; }
    public UserId uploadedById() { return uploadedById; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Attachment that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
