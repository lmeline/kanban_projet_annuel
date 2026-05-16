package fr.esgi.fx.kanban.domain.user.exceptions;

public class EmailException extends RuntimeException {
    public static class InvalidFormat extends EmailException {
        public InvalidFormat() {
            super("Format d'email invalide");
        }
    }

    private EmailException(String message) {
        super(message);
    }
}
