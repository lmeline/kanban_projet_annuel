package fr.esgi.fx.kanban.application.shared.exceptions;

import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Base class for all notification-pipeline failures raised at processing time
 * (typically inside event listeners that produce emails or other channel messages).
 * Each specific case is declared as a nested final subclass so callers can
 * pattern-match on the exact reason.
 */
public class NotificationException extends RuntimeException {

    protected NotificationException(String message) {
        super(message);
    }

    /**
     * Thrown when a listener tries to deliver a notification to a user whose
     * record can no longer be loaded (e.g. user was deleted between event
     * emission and processing). The outbox relay catches this, increments
     * {@code attempts} and either retries or dead-letters the row.
     */
    public static final class RecipientNotFound extends NotificationException {
        public RecipientNotFound(UserId userId) {
            super("Destinataire introuvable pour la notification : " + userId.toString());
        }
    }
}
