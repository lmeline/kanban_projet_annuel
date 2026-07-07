package fr.esgi.fx.kanban.application.shared.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.Email;

/**
 * Outgoing port for sending transactional emails.
 * Adapters live in the infrastructure layer (logging, SMTP, third-party providers).
 */
public interface EmailSender {
    void send(Email to, String subject, EmailMessage content);

    /** Thrown when the underlying transport (SMTP, provider API) fails to accept the message. */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
