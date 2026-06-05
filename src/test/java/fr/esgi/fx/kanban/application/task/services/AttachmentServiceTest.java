package fr.esgi.fx.kanban.application.task.services;

import fr.esgi.fx.kanban.application.task.FakeAttachmentStorage;
import fr.esgi.fx.kanban.application.task.FakeBoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.InMemoryTaskRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentServiceTest {

    private FakeAttachmentStorage storage;
    private InMemoryTaskRepository taskRepository;
    private FakeBoardMembershipChecker membershipChecker;
    private AttachmentService service;

    private Task task;
    private UserId authorId;
    private BoardId boardId;

    @BeforeEach
    void setUp() {
        storage = new FakeAttachmentStorage();
        taskRepository = new InMemoryTaskRepository();
        membershipChecker = new FakeBoardMembershipChecker();
        service = new AttachmentService(storage, taskRepository, membershipChecker);

        boardId = BoardId.generate();
        authorId = UserId.generate();
        task = Task.create(boardId, TaskTitle.fromString("Task"), Priority.LOW, TaskTypeId.generate(), ColumnId.generate(), Position.initial());
        taskRepository.create(task);

        membershipChecker.addMember(authorId, boardId);
    }

    @Test
    void it_should_add_attachment_successfully() {
        InputStream content = new ByteArrayInputStream("hello".getBytes());
        String fileName = "test.txt";

        AttachmentId id = service.add(authorId, task.id(), content, fileName);

        assertNotNull(id);
        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(1, updatedTask.attachments().size());
        assertEquals(fileName, updatedTask.attachments().get(0).fileName().value());
        assertTrue(storage.contains(updatedTask.attachments().get(0).filepath()));
    }

    @Test
    void it_should_throw_task_not_found_when_adding_to_non_existent_task() {
        TaskId nonExistentTaskId = TaskId.generate();
        InputStream content = new ByteArrayInputStream("hello".getBytes());

        assertThrows(TaskException.NotFound.class,
                () -> service.add(authorId, nonExistentTaskId, content, "test.txt"));
    }

    @Test
    void it_should_throw_unauthorized_if_not_member_when_adding() {
        UserId strangerId = UserId.generate();
        InputStream content = new ByteArrayInputStream("hello".getBytes());

        assertThrows(TaskException.Unauthorized.class,
                () -> service.add(strangerId, task.id(), content, "test.txt"));
    }

    @Test
    void it_should_rollback_storage_if_persistence_fails_when_adding() {
        // We simulate persistence failure by using a repository that throws on save
        InMemoryTaskRepository failingRepo = new InMemoryTaskRepository() {
            @Override
            public void save(Task task) {
                throw new RuntimeException("DB Failure");
            }
        };
        failingRepo.create(task);
        AttachmentService failingService = new AttachmentService(storage, failingRepo, membershipChecker);

        InputStream content = new ByteArrayInputStream("hello".getBytes());

        assertThrows(RuntimeException.class,
                () -> failingService.add(authorId, task.id(), content, "test.txt"));

        assertTrue(storage.isEmpty(), "Storage should be empty after rollback");
    }

    @Test
    void it_should_remove_attachment_successfully() {
        InputStream content = new ByteArrayInputStream("hello".getBytes());
        AttachmentId attachmentId = service.add(authorId, task.id(), content, "test.txt");
        String path = taskRepository.findById(task.id()).orElseThrow().attachments().get(0).filepath();

        service.remove(authorId, task.id(), attachmentId);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertTrue(updatedTask.attachments().isEmpty());
        assertFalse(storage.contains(path));
    }

    @Test
    void it_should_throw_task_not_found_when_removing_from_non_existent_task() {
        AttachmentId attachmentId = AttachmentId.generate();

        assertThrows(TaskException.NotFound.class,
                () -> service.remove(authorId, TaskId.generate(), attachmentId));
    }

    @Test
    void it_should_throw_unauthorized_if_not_member_when_removing() {
        UserId strangerId = UserId.generate();
        AttachmentId attachmentId = AttachmentId.generate();

        assertThrows(TaskException.Unauthorized.class,
                () -> service.remove(strangerId, task.id(), attachmentId));
    }

    @Test
    void it_should_throw_attachment_not_found_when_removing_non_existent_attachment() {
        AttachmentId nonExistentAttachmentId = AttachmentId.generate();

        assertThrows(TaskException.AttachmentNotFound.class,
                () -> service.remove(authorId, task.id(), nonExistentAttachmentId));
    }

    @Test
    void it_should_handle_multiple_attachments() {
        service.add(authorId, task.id(), new ByteArrayInputStream("content1".getBytes()), "file1.txt");
        service.add(authorId, task.id(), new ByteArrayInputStream("content2".getBytes()), "file2.txt");

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(2, updatedTask.attachments().size());
    }

    @Test
    void it_should_remove_correct_attachment_among_multiple() {
        AttachmentId id1 = service.add(authorId, task.id(), new ByteArrayInputStream("c1".getBytes()), "f1.txt");
        AttachmentId id2 = service.add(authorId, task.id(), new ByteArrayInputStream("c2".getBytes()), "f2.txt");

        Task taskBeforeRemove = taskRepository.findById(task.id()).orElseThrow();
        String path1 = taskBeforeRemove.attachments().stream().filter(a -> a.id().equals(id1)).findFirst().get().filepath();
        String path2 = taskBeforeRemove.attachments().stream().filter(a -> a.id().equals(id2)).findFirst().get().filepath();

        service.remove(authorId, task.id(), id1);

        Task updatedTask = taskRepository.findById(task.id()).orElseThrow();
        assertEquals(1, updatedTask.attachments().size());
        assertEquals(id2, updatedTask.attachments().get(0).id());
        assertFalse(storage.contains(path1));
        assertTrue(storage.contains(path2));
    }
}
