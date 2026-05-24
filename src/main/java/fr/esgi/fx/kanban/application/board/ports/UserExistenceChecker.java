package fr.esgi.fx.kanban.application.board.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Application-layer lookup port answering whether a user exists in the system.
 * Used by command handlers needing to validate cross-aggregate references to
 * a user (e.g. before adding it as a board member).
 */
public interface UserExistenceChecker {

    /**
     * @return {@code true} if a user with this identity exists,
     *         {@code false} otherwise.
     */
    boolean exists(UserId userId);
}
