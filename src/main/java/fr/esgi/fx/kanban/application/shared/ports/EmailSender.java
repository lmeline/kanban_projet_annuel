package fr.esgi.fx.kanban.application.shared.ports;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;

/**
 * Outgoing port for sending transactional emails.
 * Adapters live in the infrastructure layer (logging, SMTP, third-party providers).
 */
public interface EmailSender {

    /**
     * Sends the given content to the recipient.
     *
     * @param to      recipient address.
     * @param content subject and HTML body of the email.
     */
    void send(Email to, EmailContent content);

    /** Thrown when the underlying transport (SMTP, provider API) fails to accept the message. */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
