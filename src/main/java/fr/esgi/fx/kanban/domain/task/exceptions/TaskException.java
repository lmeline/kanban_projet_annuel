package fr.esgi.fx.kanban.domain.task.exceptions;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Base class for all domain exceptions raised by the Task aggregate.
 * Each specific failure mode is declared as a nested final subclass so callers can
 * react with pattern matching on the exact case.
 */
public class TaskException extends RuntimeException {
    protected TaskException(String message) {
        super(message);
    }

    protected TaskException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Thrown when a Task cannot be loaded from persistence. */
    public static final class NotFound extends TaskException {
        public NotFound(TaskId taskId) {
            super("La tâche n'a pas été trouvée : " + taskId.toString());
        }
    }

    /** Thrown when a Comment is referenced but does not belong to the task. */
    public static final class CommentNotFound extends TaskException {
        public CommentNotFound(CommentId commentId) {
            super("Le commentaire n'a pas été trouvé : " + commentId.toString());
        }
    }

    /** Thrown when an Attachment is referenced but does not belong to the task. */
    public static final class AttachmentNotFound extends TaskException {
        public AttachmentNotFound(AttachmentId attachmentId) {
            super("La pièce jointe n'a pas été trouvée : " + attachmentId.toString());
        }
    }

    /** Thrown when the acting user is not allowed to perform the operation. */
    public static final class Unauthorized extends TaskException {
        public Unauthorized() {
            super("Action non autorisée sur cette tâche");
        }
    }

    /**
     * Thrown when a column or task type referenced by the command does not belong
     * to the board owning the task. Cross-aggregate integrity check.
     */
    public static final class IntegrityViolation extends TaskException {
        public IntegrityViolation(BoardId boardId) {
            super("La colonne ou le type de tâche n'appartient pas au board : " + boardId.toString());
        }
    }

    /** Thrown when the target user of an assignment is not a member of the board. */
    public static final class InvalidUser extends TaskException {
        public InvalidUser(UserId userId) {
            super("L'utilisateur n'est pas membre du board : " + userId.toString());
        }
    }

    /** Thrown when a comment edit / removal is attempted by a user who isn't its author. */
    public static final class NotCommentAuthor extends TaskException {
        public NotCommentAuthor() {
            super("Seul l'auteur du commentaire peut le modifier ou le supprimer");
        }
    }

    /** Wraps any infrastructure failure of the task repository. */
    public static final class RepositoryFailure extends TaskException {
        public RepositoryFailure(Throwable cause) {
            super("Erreur de persistance de la tâche", cause);
        }
    }
}
