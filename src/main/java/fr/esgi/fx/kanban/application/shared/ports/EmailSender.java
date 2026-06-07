package fr.esgi.fx.kanban.application.shared.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.Email;

/**
 * Outgoing port for sending transactional emails.
 * Adapters live in the infrastructure layer (logging, SMTP, third-party providers).
 */
public interface EmailSender {
    void send(Email to, String subject, String body);
}
