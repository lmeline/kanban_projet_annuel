package fr.esgi.fx.kanban.infrastructure.board.adapters;

import fr.esgi.fx.kanban.domain.board.ports.MemberAssignmentCleaner;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

public final class H2MemberAssignmentCleaner extends H2Repository implements MemberAssignmentCleaner {
    public H2MemberAssignmentCleaner(JdbcTemplate database) {
        super(database);
    }

    @Override
    public void unassignRelatedTasks(BoardId boardId, UserId memberId) {
        try {
            database.update(
                    "UPDATE tasks SET assignee_id = NULL WHERE board_id = ? AND assignee_id = ?",
                    boardId.value(),
                    memberId.value()
            );
        } catch (DatabaseException e) {
            throw new MemberAssignmentCleaner.Failed(e);
        }
    }
}
