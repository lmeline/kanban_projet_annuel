package fr.esgi.fx.kanban.application.board.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public interface UserExistenceChecker {
    boolean exists(UserId userId);
}
