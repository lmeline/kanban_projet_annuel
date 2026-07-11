package fr.esgi.fx.kanban.application.task.listeners;

import fr.esgi.fx.kanban.application.shared.exceptions.NotificationException;
import fr.esgi.fx.kanban.application.shared.ports.EmailContent;
import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.application.shared.ports.EmailTemplateRenderer;
import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.task.events.TaskAssignedEvent;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;

import java.util.Map;
import java.util.Optional;

/**
 * Reacts to a {@link TaskAssignedEvent} by sending a notification email to the
 * newly assigned user. Invoked by the outbox dispatcher when a row of type
 * {@code "TaskAssignedEvent"} is polled.
 *
 * <p>Two safeguards keep the notification meaningful when the assignee changed
 * rapidly between emission and processing:
 * <ul>
 *     <li>the relay only picks events older than its configured delay (so
 *     near-simultaneous re-assignments accumulate before any of them is
 *     processed);</li>
 *     <li>this listener re-reads the current task state and skips silently if
 *     the event's assignee is no longer the current one — a stale fact does
 *     not deserve an email.</li>
 * </ul>
 * </p>
 *
 * <p>Resolves the assignee via the user query port at processing time so the
 * notification reflects the most up-to-date user record. If the user no longer
 * exists, a {@link NotificationException.RecipientNotFound} is raised — the
 * relay catches it, increments {@code attempts}, and eventually dead-letters
 * the row.</p>
 */
public final class TaskAssignedListener {

    private final UserQueryRepository userQueryRepository;
    private final TaskQueryRepository taskQueryRepository;
    private final EmailSender emailSender;
    private final EmailTemplateRenderer templateRenderer;

    public TaskAssignedListener(
            UserQueryRepository userQueryRepository,
            TaskQueryRepository taskQueryRepository,
            EmailSender emailSender,
            EmailTemplateRenderer templateRenderer
    ) {
        this.userQueryRepository = userQueryRepository;
        this.taskQueryRepository = taskQueryRepository;
        this.emailSender = emailSender;
        this.templateRenderer = templateRenderer;
    }

    /**
     * Processes one {@link TaskAssignedEvent}: skips it silently if it is no
     * longer relevant (task deleted or re-assigned), otherwise resolves the
     * current assignee, renders the notification and hands it to the email sender.
     *
     * @param event the assignment event pulled from the outbox.
     */
    public void handle(TaskAssignedEvent event) {
        if (!isStillRelevant(event)) return;

        UserReadModel assignee = userQueryRepository.retrieveUser(event.assigneeId())
                .orElseThrow(() -> new NotificationException.RecipientNotFound(event.assigneeId()));

        String subject = "Vous avez été assigné à une tâche";
        String html = templateRenderer.render("task-assigned", Map.of(
                "userName", assignee.userName(),
                "taskTitle", event.title().value()
        ));

        emailSender.send(Email.fromString(assignee.email()), new EmailContent(subject, html));
    }

    /**
     * Verifies that the assignee in the event still matches the current state of
     * the task. Returns {@code false} when the task has been deleted or
     * re-assigned to someone else since the event was emitted.
     */
    private boolean isStillRelevant(TaskAssignedEvent event) {
        Optional<TaskReadModel> current = taskQueryRepository.retrieveTask(event.taskId());
        if (current.isEmpty()) return false;

        String currentAssigneeId = current.get().assigneeId();
        String eventAssigneeId = event.assigneeId().value().toString();
        return eventAssigneeId.equals(currentAssigneeId);
    }
}
