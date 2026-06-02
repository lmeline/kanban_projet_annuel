package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;

import java.io.InputStream;

/**
 * Binary storage abstraction for task attachments.
 *
 * <p>The application service streams the uploaded body directly through
 * {@link #store(AttachmentId, InputStream, String)} so the bytes never live in
 * the JVM heap as a {@code byte[]} for the duration of the operation. The caller
 * provides the {@link AttachmentId} so the implementation can derive a
 * deterministic storage key from it (typically {@code <attachmentId>.<ext>}),
 * making a stored file traceable back to its row at a glance.</p>
 *
 * <p>{@link #delete(String)} is invoked by the application service as a rollback
 * step when the binary has been written but the surrounding aggregate operation
 * could not be completed (auth refused, persistence failure, …).</p>
 */
public interface AttachmentStorage {

    /**
     * Streams the input to storage and returns the storage path used to retrieve
     * the binary later. The implementation must not buffer the entire content in
     * memory.
     *
     * @param attachmentId     identity of the attachment being uploaded; used by
     *                         the adapter to build the deterministic storage key.
     * @param content          binary stream produced by the multipart part.
     * @param originalFileName name as submitted by the client, used only to derive
     *                         an extension on disk — never used as the final storage key.
     * @return an opaque, implementation-defined storage path.
     */
    String store(AttachmentId attachmentId, InputStream content, String originalFileName);

    /**
     * Best-effort removal of a previously stored binary. Silent if the file is
     * missing; throws {@link Failure} only on infrastructure errors.
     */
    void delete(String storagePath);

    /** Thrown when the underlying storage write or delete fails. */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
