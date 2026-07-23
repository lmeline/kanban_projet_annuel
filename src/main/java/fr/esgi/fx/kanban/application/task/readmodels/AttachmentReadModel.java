package fr.esgi.fx.kanban.application.task.readmodels;

/**
 * Projection of an attachment inside a {@link TaskReadModel}.
 * Exposes the identity, the storage path used by download endpoints, the original
 * file name kept for display, and the uploader identity.
 */
public record AttachmentReadModel(
        String id,
        String filepath,
        String fileName,
        String uploadedById
) {}
