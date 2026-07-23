package fr.esgi.fx.kanban.domain.user.exceptions;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

public class UserException extends RuntimeException {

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
        public UserNameAlreadyTaken(UserName userName) {
            super("Pseudo déjà utilisé : " + userName.value());
        }
    }

    public static class InvalidCredentials extends UserException {
        public InvalidCredentials() {
            super("Identifiants incorrects");
        }
    }

    public static class RepositoryFailure extends UserException {
        public RepositoryFailure(Exception cause) {
            super("Erreur lors de la sauvegarde de l'utilisateur : " + cause.getMessage(), cause);
        }
    }

    public static class IdenticalPassword extends UserException {
        public IdenticalPassword() {
            super("Le nouveau mot de passe doit être différent de l'actuel");
        }
    }

    public static class OwnsBoards extends UserException {
        public OwnsBoards(UserId id) {
            super("Impossible de supprimer un utilisateur propriétaire d'un ou plusieurs tableaux : " + id.value());
        }
    }

    private UserException(String message) {
        super(message);
    }

    private UserException(String message, Throwable cause) {
        super(message, cause);
    }
}
