package fr.esgi.fx.kanban.infrastructure.task.adapters;

import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FilesystemAttachmentStorageTest {

    @TempDir
    Path tempDir;

    private FilesystemAttachmentStorage storage;

    @BeforeEach
    void setUp() {
        storage = new FilesystemAttachmentStorage(tempDir);
    }

    @Test
    void it_should_store_file_with_correct_extension() throws IOException {
        AttachmentId id = AttachmentId.generate();
        InputStream content = new ByteArrayInputStream("hello".getBytes());
        String originalName = "test.PDF";

        String key = storage.store(id, content, originalName);

        assertTrue(key.startsWith(id.value().toString()));
        assertTrue(key.endsWith(".pdf"));
        
        Path storedFile = tempDir.resolve(key);
        assertTrue(Files.exists(storedFile));
        assertEquals("hello", Files.readString(storedFile));
    }

    @Test
    void it_should_store_file_without_extension_if_none_provided() throws IOException {
        AttachmentId id = AttachmentId.generate();
        InputStream content = new ByteArrayInputStream("hello".getBytes());

        String key = storage.store(id, content, "test");

        assertEquals(id.value().toString(), key);
        assertTrue(Files.exists(tempDir.resolve(key)));
    }

    @Test
    void it_should_delete_stored_file() throws IOException {
        AttachmentId id = AttachmentId.generate();
        String key = storage.store(id, new ByteArrayInputStream("hello".getBytes()), "test.txt");
        
        storage.delete(key);

        assertFalse(Files.exists(tempDir.resolve(key)));
    }

    @Test
    void it_should_not_fail_when_deleting_non_existent_file() {
        assertDoesNotThrow(() -> storage.delete("non-existent-file.txt"));
    }

    @Test
    void it_should_sanitize_extension() throws IOException {
        AttachmentId id = AttachmentId.generate();
        String key = storage.store(id, new ByteArrayInputStream("h".getBytes()), "test.p d f !");
        
        // extractExtension replaces [^a-z0-9] with ""
        // "p d f !" -> dot is last, wait
        // "test.p d f !" -> dot is at index 4.
        // substring(5) -> "p d f !"
        // replaceAll -> "pdf"
        assertTrue(key.endsWith(".pdf"));
    }
}
