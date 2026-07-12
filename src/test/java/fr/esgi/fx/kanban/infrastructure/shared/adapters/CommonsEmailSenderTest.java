package fr.esgi.fx.kanban.infrastructure.shared.adapters;

import fr.esgi.fx.kanban.application.shared.ports.EmailContent;
import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.infrastructure.shared.config.SmtpConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommonsEmailSender Unit Tests")
class CommonsEmailSenderTest {

    @Test
    @DisplayName("Should throw EmailSender.Failure when sender email in SMTP configuration is invalid")
    void shouldThrowFailureForInvalidFromAddress() {
        // Arrange: SmtpConfig has an invalid "from" email format
        SmtpConfig config = new SmtpConfig(
                "localhost",
                25,
                "invalid-from-email",
                "user",
                "password"
        );
        CommonsEmailSender sender = new CommonsEmailSender(config);

        Email recipient = Email.fromString("recipient@test.com");
        EmailContent content = new EmailContent("Subject", "<p>Body</p>");

        // Act & Assert: Should catch EmailException and wrap it in EmailSender.Failure
        assertThrows(EmailSender.Failure.class, () -> sender.send(recipient, content));
    }

    @Test
    @DisplayName("Should throw EmailSender.Failure when connecting to non-existent SMTP host")
    void shouldThrowFailureForConnectionIssues() {
        // Arrange: SmtpConfig has valid format but points to a non-existent host on a closed port
        SmtpConfig config = new SmtpConfig(
                "non-existent-smtp-host.invalid",
                25,
                "sender@test.com",
                "", // no auth
                ""
        );
        CommonsEmailSender sender = new CommonsEmailSender(config);

        Email recipient = Email.fromString("recipient@test.com");
        EmailContent content = new EmailContent("Subject", "<p>Body</p>");

        // Act & Assert: Attempting to connect should fail and throw EmailSender.Failure
        assertThrows(EmailSender.Failure.class, () -> sender.send(recipient, content));
    }
}
