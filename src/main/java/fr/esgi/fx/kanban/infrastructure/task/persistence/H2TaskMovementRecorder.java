package fr.esgi.fx.kanban.infrastructure.task.persistence;

import fr.esgi.fx.kanban.application.task.ports.TaskMovementRecorder;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

public final class H2TaskMovementRecorder extends H2Repository implements TaskMovementRecorder {

    public H2TaskMovementRecorder(JdbcTemplate database) {
        super(database);
    }

    @Override
    public void record(TaskId taskId, ColumnId fromColumnId, ColumnId toColumnId, UserId actorId) {
        try {
            database.update(
                    "INSERT INTO task_column_transitions (id, task_id, from_column_id, to_column_id, actor_id) VALUES (?, ?, ?, ?, ?)",
                    Identifiers.generate(),
                    taskId.value(),
                    fromColumnId != null ? fromColumnId.value() : null,
                    toColumnId.value(),
                    actorId.value()
            );
        } catch (DatabaseException e) {
            throw new Failure(e);
        }
    }
}
