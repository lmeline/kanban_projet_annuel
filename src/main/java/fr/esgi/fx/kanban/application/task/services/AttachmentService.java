package fr.esgi.fx.kanban.application.task.services;

import fr.esgi.fx.kanban.application.task.ports.AttachmentStorage;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.domain.task.Attachment;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.FileName;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.io.InputStream;

/**
 * Application service orchestrating attachment-related operations on a {@link Task}.
 *
 * <p>Unlike the standard CQRS command handlers, this service deliberately accepts
 * an {@link InputStream}: the upload pipeline streams the binary directly to the
 * {@link AttachmentStorage} <em>before</em> touching the aggregate, so a 25 MB file
 * never lives as a {@code byte[]} in memory for the duration of the operation.
 * Authorisation, persistence and rollback are all handled here so the domain stays
 * agnostic of any IO concern.</p>
 *
 * @implNote Living with {@code InputStream} in the application layer is a
 *           pragmatic concession typical of upload pipelines: the IO concept is
 *           kept at the boundary, the domain remains free of it.
 */
public final class AttachmentService {

    private final AttachmentStorage storage;
    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;

    public AttachmentService(
            AttachmentStorage storage,
            TaskRepository taskRepository,
            BoardMembershipChecker membershipChecker
    ) {
        this.storage = storage;
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
    }

    /**
     * Streams a binary to storage and attaches it to the target task.
     *
     * <p>Order of operations:
     * <ol>
     *     <li>load the task; if missing → {@link TaskException.NotFound}</li>
     *     <li>verify the author is a member of the board; if not → {@link TaskException.Unauthorized}</li>
     *     <li>generate an {@link AttachmentId} and stream the binary to
     *         {@link AttachmentStorage#store} (the storage derives a path from the id)</li>
     *     <li>add the attachment to the aggregate and persist it</li>
     * </ol>
     * Authorisation is checked <em>before</em> writing to storage so a refused
     * upload doesn't waste an IO. A {@link AttachmentStorage#delete} rollback is
     * triggered only if step 4 (persistence) raises after the binary is on disk.</p>
     *
     * @return the identity of the newly attached file.
     */
    public AttachmentId add(UserId authorId, TaskId taskId, InputStream content, String originalFileName) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskException.NotFound(taskId));

        if (!membershipChecker.isMember(authorId, task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        AttachmentId attachmentId = AttachmentId.generate();
        String storagePath = storage.store(attachmentId, content, originalFileName);

        try {
            task.attach(attachmentId, storagePath, FileName.fromString(originalFileName), authorId);
            taskRepository.save(task);
            return attachmentId;
        } catch (RuntimeException e) {
            storage.delete(storagePath);
            throw e;
        }
    }

    /**
     * Removes an attachment from a task and best-effort deletes the underlying file.
     *
     * <p>Order of operations:
     * <ol>
     *     <li>load the task; if missing → {@link TaskException.NotFound}</li>
     *     <li>verify the author is a member of the board; if not → {@link TaskException.Unauthorized}</li>
     *     <li>resolve the attachment's storage path inside the aggregate;
     *         if missing → {@link TaskException.AttachmentNotFound}</li>
     *     <li>remove it from the aggregate and persist the change</li>
     *     <li>best-effort delete the binary on disk</li>
     * </ol>
     * Persistence happens <em>before</em> the storage delete so a failed file
     * delete leaves at worst an orphan file (cleanable later by a cron),
     * never a row pointing to a missing file.</p>
     */
    public void remove(UserId authorId, TaskId taskId, AttachmentId attachmentId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskException.NotFound(taskId));

        if (!membershipChecker.isMember(authorId, task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        String storagePath = task.attachments().stream()
                .filter(a -> a.id().equals(attachmentId))
                .findFirst()
                .map(Attachment::filepath)
                .orElseThrow(() -> new TaskException.AttachmentNotFound(attachmentId));

        task.removeAttachment(attachmentId);
        taskRepository.save(task);
        storage.delete(storagePath);
    }
}
