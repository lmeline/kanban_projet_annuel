package fr.esgi.fx.kanban.domain.board.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Domain service that nullifies the assignments held by a member on the tasks of
 * a board. Required to preserve the cross-aggregate invariant « no task is
 * assigned to a non-member » when a member is removed from a board.
 * Implementations live in the infrastructure layer.
 */
public interface MemberAssignmentCleaner {

    /**
     * Nullifies the assignment of every task of the given board that was assigned
     * to the given member.
     *
     * @param boardId  Identity of the board whose tasks must be cleaned.
     * @param memberId Identity of the member whose assignments must be nullified.
     */
    void unassignRelatedTasks(BoardId boardId, UserId memberId);

    /**
     * Thrown when the underlying persistence operation fails.
     * Wraps the original cause so it can be inspected upstream.
     */
    final class Failed extends RuntimeException {
        public Failed(Throwable cause) { super(cause); }
    }
}
