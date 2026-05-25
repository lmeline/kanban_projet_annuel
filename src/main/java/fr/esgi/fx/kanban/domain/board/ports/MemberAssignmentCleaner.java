package fr.esgi.fx.kanban.domain.board.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public interface MemberAssignmentCleaner {
    void unassignRelatedTasks(BoardId boardId, UserId memberId);

    final class Failed extends RuntimeException {
        public Failed(Throwable cause) { super(cause); }
    }
}
