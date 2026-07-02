package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Cross-aggregate lookup port answering whether a user is currently a member
 * of a given board. Used by the Task context command handlers to enforce
 * authorisation (the actor must be a member to mutate the task) and assignment
 * integrity (only members can become assignees).
 *
 * <p>Implementations live in the infrastructure layer, typically co-located with
 * {@link fr.esgi.fx.kanban.domain.board.ports.BoardRepository} since they share
 * the same persistence access to the {@code boards_members} table.</p>
 */
public interface BoardMembershipChecker {

    /**
     * @return {@code true} if {@code userId} is currently a member of {@code boardId},
     *         {@code false} otherwise (including when the user or the board does not exist).
     */
    boolean isMember(UserId userId, BoardId boardId);

    /**
     * Thrown when the underlying persistence lookup fails.
     * Wraps the original cause so it can be inspected upstream.
     */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
