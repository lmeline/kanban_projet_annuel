package fr.esgi.fx.kanban.domain.user.exceptions;

public class PasswordException extends RuntimeException {
    public static class Empty extends PasswordException {
        public Empty() {
            super("Le mot de passe ne peut pas être vide");
        }
    }
    public static class TooShort extends PasswordException {
        public TooShort() {
            super("8 caractères minimum");
        }
    }
    public static class MissingUpperCase extends PasswordException {
        public MissingUpperCase() {
            super("Au moins une majuscule requise");
        }
    }
    public static class MissingLowerCase extends PasswordException {
        public MissingLowerCase() {
            super("Au moins une minuscule requise");
        }
    }
    public static class MissingDigit extends PasswordException {
        public MissingDigit() {
            super("Au moins un chiffre requis");
        }
    }
    public static class MissingSpecialChar extends PasswordException {
        public MissingSpecialChar() {
            super("Au moins un caractère spécial requis");
        }
    }

    private PasswordException(String message) {
        super(message);
    }
}
