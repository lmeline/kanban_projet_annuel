package fr.esgi.fx.kanban.application.task.listeners;

import fr.esgi.fx.kanban.application.shared.exceptions.NotificationException;
import fr.esgi.fx.kanban.application.shared.ports.EmailContent;
import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.application.shared.ports.EmailTemplateRenderer;
import fr.esgi.fx.kanban.application.task.FakeTaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.user.InMemoryUserQueryRepository;
import fr.esgi.fx.kanban.domain.task.events.TaskAssignedEvent;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TaskAssignedListener Unit Tests")
class TaskAssignedListenerTest {

    private InMemoryUserQueryRepository userRepo;
    private FakeTaskQueryRepository taskRepo;
    private EmailSenderSpy emailSenderSpy;
    private EmailTemplateRendererStub templateRenderer;
    private TaskAssignedListener listener;

    private UserId userId;
    private TaskId taskId;
    private TaskTitle taskTitle;
    private TaskAssignedEvent event;

    @BeforeEach
    void setUp() {
        userRepo = new InMemoryUserQueryRepository();
        taskRepo = new FakeTaskQueryRepository();
        emailSenderSpy = new EmailSenderSpy();
        templateRenderer = new EmailTemplateRendererStub();
        listener = new TaskAssignedListener(userRepo, taskRepo, emailSenderSpy, templateRenderer);

        userId = UserId.generate();
        taskId = TaskId.generate();
        taskTitle = TaskTitle.fromString("Test Task");
        event = TaskAssignedEvent.create(taskId, taskTitle, userId, BoardId.generate());
    }

    @Test
    @DisplayName("Should send assignment notification email when event is still relevant")
    void shouldSendEmailWhenRelevant() {
        // Arrange
        userRepo.add(userId, "bob@test.com", "bob");
        
        // Task still exists and has the same assignee
        TaskReadModel task = new TaskReadModel(
                taskId.toString(),
                taskTitle.value(),
                "MEDIUM",
                "type-1",
                userId.toString(),
                "col-1",
                "Content",
                List.of(),
                List.of(),
                List.of(),
                "board-1",
                "2026-07-12T10:00:00"
        );
        taskRepo.addTask(taskId, task);

        // Act
        listener.handle(event);

        // Assert
        assertTrue(emailSenderSpy.wasCalled);
        assertEquals("bob@test.com", emailSenderSpy.recipient.value());
        assertEquals("Vous avez été assigné à une tâche", emailSenderSpy.content.subject());
        assertTrue(emailSenderSpy.content.html().contains("Rendered: task-assigned"));
    }

    @Test
    @DisplayName("Should skip silently when task was re-assigned to a different user")
    void shouldSkipWhenReassigned() {
        // Arrange
        userRepo.add(userId, "bob@test.com", "bob");
        
        // Task has different assignee now
        TaskReadModel task = new TaskReadModel(
                taskId.toString(),
                taskTitle.value(),
                "MEDIUM",
                "type-1",
                UserId.generate().toString(), // different assignee
                "col-1",
                "Content",
                List.of(),
                List.of(),
                List.of(),
                "board-1",
                "2026-07-12T10:00:00"
        );
        taskRepo.addTask(taskId, task);

        // Act
        listener.handle(event);

        // Assert
        assertFalse(emailSenderSpy.wasCalled);
    }

    @Test
    @DisplayName("Should skip silently when task was deleted")
    void shouldSkipWhenTaskDeleted() {
        // Arrange
        userRepo.add(userId, "bob@test.com", "bob");
        // Task not in taskRepo (simulates deletion)

        // Act
        listener.handle(event);

        // Assert
        assertFalse(emailSenderSpy.wasCalled);
    }

    @Test
    @DisplayName("Should throw RecipientNotFound when assignee user does not exist")
    void shouldThrowExceptionWhenUserNotFound() {
        // Arrange
        // Task exists and assignee matches
        TaskReadModel task = new TaskReadModel(
                taskId.toString(),
                taskTitle.value(),
                "MEDIUM",
                "type-1",
                userId.toString(),
                "col-1",
                "Content",
                List.of(),
                List.of(),
                List.of(),
                "board-1",
                "2026-07-12T10:00:00"
        );
        taskRepo.addTask(taskId, task);
        // User not in userRepo

        // Act & Assert
        assertThrows(NotificationException.RecipientNotFound.class, () -> listener.handle(event));
        assertFalse(emailSenderSpy.wasCalled);
    }

    private static class EmailSenderSpy implements EmailSender {
        public boolean wasCalled = false;
        public Email recipient;
        public EmailContent content;

        @Override
        public void send(Email to, EmailContent content) {
            this.wasCalled = true;
            this.recipient = to;
            this.content = content;
        }
    }

    private static class EmailTemplateRendererStub implements EmailTemplateRenderer {
        @Override
        public String render(String templateName, Map<String, Object> model) {
            return "Rendered: " + templateName + " with " + model.toString();
        }
    }
}
