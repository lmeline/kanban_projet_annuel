package fr.esgi.fx.kanban.domain.board.exceptions;

/**
 * Domain exceptions related to the {@link fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole} value object.
 */
public class BoardRoleException extends RuntimeException {

    protected BoardRoleException(String message) { super(message); }

    /**
     * Thrown when a null value is supplied where a board role is required.
     */
    public static final class NullValue extends BoardRoleException {
        public NullValue() {
            super("Le rôle d'un membre dans le board ne peut pas être null");
        }
    }

    /**
     * Thrown when a string cannot be parsed into a known {@link fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole}.
     */
    public static final class InvalidRole extends BoardRoleException {
        public InvalidRole(String invalidRole) {
            super("Le rôle de board " + invalidRole + " n'existe pas");
        }
    }
}
