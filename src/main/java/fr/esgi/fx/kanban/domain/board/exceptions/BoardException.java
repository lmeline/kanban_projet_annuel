package fr.esgi.fx.kanban.domain.board.exceptions;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Base class for all domain exceptions raised by the Board aggregate.
 * Each specific failure mode is declared as a sealed-style nested final subclass
 * so callers can react with pattern matching on the exact case.
 */
public class BoardException extends RuntimeException {

    protected BoardException(String message) { super(message); }
    protected BoardException(String message, Throwable cause) { super(message, cause); }

    /**
     * Thrown when a Board cannot be loaded from persistence.
     */
    public static final class NotFound extends BoardException {
        public NotFound(BoardId id) {
            super("Board introuvable : " + id);
        }
    }

    public static final class Unauthorized extends BoardException {
        public Unauthorized() {
            super("Action/Accès non autorisée sur ce board");
        }
    }

    public static final class MemberNotFound extends BoardException {
        public MemberNotFound(UserId userId) { super("Membre introuvable : " + userId); }
    }

    /**
     * Thrown when persistence of a board fails at the infrastructure layer.
     * Wraps the underlying {@link Throwable} cause so it can be inspected upstream.
     */
    public static final class RepositoryFailure extends BoardException {
        public RepositoryFailure(Throwable cause) {
            super("Erreur lors de la sauvegarde du board : " + cause.getMessage(), cause);
        }
    }

    public static final class NoColumns extends BoardException {
        public NoColumns() {
            super("Un board doit avoir au moins une colonne");
        }
    }

    public static final class NoTaskTypes extends BoardException {
        public NoTaskTypes() {
            super("Un board doit avoir au moins un type de tâche");
        }
    }

    public static final class NoOwner extends BoardException {
        public NoOwner() {
            super("Un board doit avoir au moins un OWNER");
        }
    }

    /**
     * Thrown when a task type cannot be located within the board by its id.
     */
    public static final class TaskTypeNotFound extends BoardException {
        public TaskTypeNotFound(TaskTypeId taskTypeId) {
            super("Le type de tâche demandé n'existe pas dans le board : " + taskTypeId.value());
        }
    }

    /**
     * Thrown when adding or updating a task type with a label already used by another
     * task type within the same board.
     */
    public static final class TaskTypeLabelAlreadyTaken extends BoardException {
        public TaskTypeLabelAlreadyTaken(Label label) {
            super("Un type de tâche avec ce label existe déjà dans le board : " + label.value());
        }
    }

    /**
     * Thrown when adding or updating a task type with a color already used by another
     * task type within the same board.
     */
    public static final class TaskTypeColorAlreadyTaken extends BoardException {
        public TaskTypeColorAlreadyTaken(Color color) {
            super("Un type de tâche avec cette couleur existe déjà dans le board : " + color.value());
        }
    }

    /**
     * Thrown when removing a task type would leave the board without any,
     * violating the aggregate invariant of at least one task type per board.
     */
    public static final class LastTaskTypeProtected extends BoardException {
        public LastTaskTypeProtected(Label label) {
            super("Le type de tâche " + label.value() + " est le dernier du board et ne peut pas être supprimé");
        }
    }

    /**
     * Thrown when a task type removal is refused because tasks still reference it.
     * The cross-aggregate check is performed by the application layer before the
     * mutation is attempted.
     */
    public static final class TaskTypeHasDependencies extends BoardException {
        public TaskTypeHasDependencies(Label label) {
            super("Le type de tâche " + label.value() + " est référencé par des tâches, supprimez ou mettez à jour ces tâches avant de retenter");
        }
    }

    /**
     * Thrown when attempting to add a user as member of a board where they
     * are already present.
     */
    public static final class MemberAlreadyPresent extends BoardException {
        public MemberAlreadyPresent(UserId memberId) {
            super("L'utilisateur `" + memberId.toString() + "` est déjà présent dans ce board");
        }
    }

    /**
     * Thrown when an action references a user identity that does not exist
     * in the system.
     */
    public static final class UnknownUser extends BoardException {
        public UnknownUser(UserId userId) {
            super("L'identifiant `" + userId.toString() + "` ne correspond à aucun utilisateur connu");
        }
    }

    /**
     * Thrown when an operation targets a member who currently holds the OWNER role.
     * The owner's role can only be changed through an ownership transfer.
     */
    public static final class OwnerProtected extends BoardException {
        public OwnerProtected() {
            super("L'utilisateur propriétaire du tableau ne peut pas changer de rôle hormis dans une action de transfert de propriété");
        }
    }

    /**
     * Thrown when an operation attempts to assign the OWNER role through a regular
     * role change. The OWNER role can only be granted through an ownership transfer.
     */
    public static final class OwnerAssignmentForbidden extends BoardException {
        public OwnerAssignmentForbidden() {
            super("Le rôle OWNER ne peut pas être attribué via un changement de rôle, il doit faire l'objet d'un transfert de propriété");
        }
    }

    public static final class ColumnNotFound extends BoardException {
        public ColumnNotFound(ColumnId columnId) {
            super("La colonne demandée n'existe pas dans le board : " + columnId.toString());
        }
    }

    public static final class ColumnLabelAlreadyTaken extends BoardException {
        public ColumnLabelAlreadyTaken(Label label) {
            super("Le label " + label.value() + " est déjà utilisé par une colonne de ce board");
        }
    }

    public static final class ColumnColorAlreadyTaken extends BoardException {
        public ColumnColorAlreadyTaken(Color color) {
            super("La couleur " + color.value() + " est déjà utilisée par une colonne de ce board");
        }
    }

    public static final class MaxColumnReached extends BoardException {
        public MaxColumnReached(Integer limit) {
            super("Un board ne peut contenir plus de " + limit + " colonnes");
        }
    }

    public static class LastColumnProtected extends BoardException {
        public LastColumnProtected(Label label) {
            super("La colonne " + label.value() + " est la dernière du board et ne peut pas être supprimée");
        }
    }

    /**
     * Thrown when a column removal is refused because tasks still reference it.
     * The cross-aggregate check is performed by the application layer before the
     * mutation is attempted.
     */
    public static final class ColumnHasDependencies extends BoardException {
        public ColumnHasDependencies(Label label) {
            super("La colonne " + label.value() + " est référencée par des tâches, supprimez ou déplacez ces tâches avant de retenter");
        }
    }

    /**
     * Thrown when a column reorder request does not contain exactly the
     * same set of column identities as the board (missing, extra or duplicate id).
     */
    public static final class ColumnReorderMismatch extends BoardException {
        public ColumnReorderMismatch() {
            super("La liste de colonnes fournie ne correspond pas exactement aux colonnes du board");
        }
    }
}
