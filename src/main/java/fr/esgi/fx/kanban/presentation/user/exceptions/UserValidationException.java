package fr.esgi.fx.kanban.presentation.user.exceptions;

import fr.esgi.fx.kanban.presentation.shared.exceptions.ValidationException;

public class UserValidationException extends ValidationException {
    private UserValidationException(String message) {
        super(message);
    }

    public static class PasswordConfirmationDoesNotMatch extends UserValidationException {
        public PasswordConfirmationDoesNotMatch() {
            super("La confirmation du mot de passe doit être identique au mot de passe");
        }
    }
}
