package fr.esgi.fx.kanban.domain.user.exceptions;

import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

public class UserException extends RuntimeException {

    public UserException(String message) {
        super(message);
    }

    public static class NotFound extends UserException {
        public NotFound(UserId id) {
            super("Aucun utilisateur trouvé avec l'id : " + id.value());
        }

        public NotFound(Email email) {
            super("Aucun utilisateur trouvé avec l'email : " + email.value());
        }

        public NotFound(UserName userName) {
            super("Aucun utilisateur trouvé avec le pseudo : " + userName.value());
        }
    }

    public static class EmailAlreadyTaken extends UserException {
        public EmailAlreadyTaken(Email email) {
            super("Email déjà utilisé : " + email.value());
        }
    }

    public static class UserNameAlreadyTaken extends UserException {
        public UserNameAlreadyTaken(Email email) {
            super("Email déjà utilisé : " + email.value());
        }
    }


    public static class InvalidCredentials extends UserException {
        public InvalidCredentials() {
            super("Identifiants incorrects");
        }
    }

    public static class InvalidEmailFormat extends UserException {
        public InvalidEmailFormat() {
            super("Format d'email invalide");
        }
    }
}
