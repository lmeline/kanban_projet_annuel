package fr.esgi.fx.kanban.application.board;

import fr.esgi.fx.kanban.application.board.ports.UserExistenceChecker;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashSet;
import java.util.Set;

public class FakeUserExistenceChecker implements UserExistenceChecker {
    private final Set<UserId> existingUsers = new HashSet<>();

    public void addExistingUser(UserId userId) {
        existingUsers.add(userId);
    }

    public void removeUser(UserId userId) {
        existingUsers.remove(userId);
    }

    @Override
    public boolean exists(UserId id) {
        return existingUsers.contains(id);
    }
}