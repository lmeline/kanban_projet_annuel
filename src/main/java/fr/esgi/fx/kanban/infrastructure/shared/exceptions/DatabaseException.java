package fr.esgi.fx.kanban.infrastructure.shared.exceptions;

public sealed class DatabaseException extends RuntimeException
        permits DatabaseException.QueryFailed,
        DatabaseException.GeneratedKeyFailed,
        DatabaseException.ConnectionFailed,
        DatabaseException.MappingFailure {

    private DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public static final class QueryFailed extends DatabaseException {
        public QueryFailed(String operation, Throwable cause) {
            super("Erreur lors de la requête : " + operation, cause);
        }
    }

    public static final class GeneratedKeyFailed extends DatabaseException {
        public GeneratedKeyFailed() {
            super("Echec récupération de l'id généré", null);
        }
    }

    public static final class ConnectionFailed extends DatabaseException {
        public ConnectionFailed(Throwable cause) {
            super("Erreur de connexion à la base", cause);
        }
    }

    public static final class MappingFailure extends DatabaseException {
        public MappingFailure(Throwable cause) {
            super("Erreur lors du mapping du résultat", cause);
        }
    }
}