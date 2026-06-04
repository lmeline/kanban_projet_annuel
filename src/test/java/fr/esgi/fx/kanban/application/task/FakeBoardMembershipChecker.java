package fr.esgi.fx.kanban.application.task;

import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashSet;
import java.util.Set;

public class FakeBoardMembershipChecker implements BoardMembershipChecker {

    private final Set<String> memberships = new HashSet<>();

    public void addMember(UserId userId, BoardId boardId) {
        memberships.add(userId.value().toString() + boardId.value().toString());
    }

    @Override
    public boolean isMember(UserId userId, BoardId boardId) {
        return memberships.contains(userId.value().toString() + boardId.value().toString());
    }
}
