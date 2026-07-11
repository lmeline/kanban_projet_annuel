package fr.esgi.fx.kanban.infrastructure.shared.outbox;

/**
 * Raised when an outbox row cannot be processed. Wraps the original failure and
 * exposes the deepest cause — the actual reason — so the relay can persist a
 * meaningful {@code last_error} rather than a generic wrapper message.
 */
final class OutboxProcessingException extends RuntimeException {

    OutboxProcessingException(Throwable cause) {
        super(cause);
    }

    /** Class name and message of the deepest cause in the chain. */
    String rootCauseMessage() {
        Throwable root = getCause() != null ? getCause() : this;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return root.getClass().getName() + ": " + root.getMessage();
    }
}
