package fr.esgi.fx.kanban.infrastructure.task.adapters;

import fr.esgi.fx.kanban.application.task.ports.AttachmentStorage;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Filesystem-backed implementation of {@link AttachmentStorage}.
 *
 * <p>Each binary is written under {@code baseDir} with a filename built from the
 * provided {@link AttachmentId} and the uploaded extension
 * (e.g. {@code 8c3e…d2.pdf}). The deterministic naming makes a file on disk
 * trivially traceable back to its row. The storage key returned to the caller is
 * just the filename — {@code baseDir} is internal to the adapter and never leaks
 * to the domain.</p>
 */
public final class FilesystemAttachmentStorage implements AttachmentStorage {

    private final Path baseDir;

    public FilesystemAttachmentStorage(Path baseDir) {
        this.baseDir = baseDir;
        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            throw new Failure(e);
        }
    }

    @Override
    public String store(AttachmentId attachmentId, InputStream content, String originalFileName) {
        String key = attachmentId.value() + extractExtension(originalFileName);
        Path target = baseDir.resolve(key);
        try {
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new Failure(e);
        }
        return key;
    }

    @Override
    public void delete(String storagePath) {
        try {
            Files.deleteIfExists(baseDir.resolve(storagePath));
        } catch (IOException e) {
            throw new Failure(e);
        }
    }

    private static String extractExtension(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) return "";
        String raw = name.substring(dot + 1).toLowerCase().replaceAll("[^a-z0-9]", "");
        return raw.isBlank() ? "" : "." + raw;
    }
}
