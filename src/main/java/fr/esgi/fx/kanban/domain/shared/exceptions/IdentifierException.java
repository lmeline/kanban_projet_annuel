package fr.esgi.fx.kanban.domain.shared.exceptions;

public class IdentifierException extends RuntimeException {
    private IdentifierException(String message) {
        super(message);
    }

    public static class NullValue extends IdentifierException {
        public NullValue() { super("Identifier cannot be null"); }
    }

    public static class InvalidFormat extends IdentifierException {
        public InvalidFormat(String value) { super("Identifiant invalide : " + value); }
    }
}
