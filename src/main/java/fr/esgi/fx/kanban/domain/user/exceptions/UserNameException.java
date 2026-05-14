package fr.esgi.fx.kanban.domain.user.exceptions;

public class UserNameException extends RuntimeException {

    public static class Empty extends UserNameException {
        public Empty() {
            super("Le pseudo ne peut pas être vide");
        }
    }

    public static class TooLong extends UserNameException {
        public TooLong() {
            super("Le pseudo ne doit pas dépasser 20 caractères");
        }
    }

    private UserNameException(String message) {
        super(message);
    }
}
