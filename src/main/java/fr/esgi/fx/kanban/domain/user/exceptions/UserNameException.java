package fr.esgi.fx.kanban.domain.user.exceptions;

public class UserNameException extends RuntimeException {

    public static class Empty extends UserNameException {
        public Empty() {
            super("Le pseudo ne peut pas être vide");
        }
    }

    public static class TooShort extends UserNameException {
        public TooShort() {
            super("Le pseudo doit contenir au moins 3 caractères");
        }
    }

    public static class TooLong extends UserNameException {
        public TooLong() {
            super("Le pseudo ne doit pas dépasser 20 caractères");
        }
    }

    public static class InvalidFormat extends UserNameException {
        public InvalidFormat() {
            super("Le pseudo ne doit contenir que des lettres, chiffres, tirets, points et underscores");
        }
    }

    public static class MustStartWithAlphaNumeric extends UserNameException {
        public MustStartWithAlphaNumeric() {
            super("Le pseudo doit commencer par une lettre ou un chiffre");
        }
    }

    private UserNameException(String message) {
        super(message);
    }
}
