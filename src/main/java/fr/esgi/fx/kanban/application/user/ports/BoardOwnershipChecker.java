package fr.esgi.fx.kanban.application.user.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Cross-aggregate lookup port answering whether a user owns at least one board.
 * Used by the User context to forbid deleting an account that still owns a board:
 * such a deletion would leave the board without an OWNER, violating a Board invariant.
 *
 * <p>Implementations live in the infrastructure layer, co-located with the Board
 * persistence since they share access to the {@code boards_members} table.</p>
 */
public interface BoardOwnershipChecker {

    /**
     * @return {@code true} if {@code userId} is the OWNER of at least one board.
     */
    boolean ownsAnyBoard(UserId userId);

    /**
     * Thrown when the underlying persistence lookup fails.
     * Wraps the original cause so it can be inspected upstream.
     */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
