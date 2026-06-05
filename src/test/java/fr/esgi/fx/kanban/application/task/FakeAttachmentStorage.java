package fr.esgi.fx.kanban.application.task;

import fr.esgi.fx.kanban.application.task.ports.AttachmentStorage;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

public class FakeAttachmentStorage implements AttachmentStorage {

    private final Set<String> storedPaths = new HashSet<>();

    @Override
    public String store(AttachmentId id, InputStream content, String originalFileName) {
        String path = "fake-storage/" + id.value().toString() + "-" + originalFileName;
        storedPaths.add(path);
        return path;
    }

    @Override
    public void delete(String filepath) {
        storedPaths.remove(filepath);
    }

    public boolean contains(String filepath) {
        return storedPaths.contains(filepath);
    }

    public boolean isEmpty() {
        return storedPaths.isEmpty();
    }

    public int count() {
        return storedPaths.size();
    }
}
