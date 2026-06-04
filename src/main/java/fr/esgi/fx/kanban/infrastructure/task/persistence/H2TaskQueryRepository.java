package fr.esgi.fx.kanban.infrastructure.task.persistence;

import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.List;
import java.util.Optional;

public final class H2TaskQueryRepository extends H2Repository implements TaskQueryRepository {
    public H2TaskQueryRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public List<TaskSummary> retrieveBoardTasks(BoardId boardId) {
        try {
            return database.queryMany(
                    "SELECT * FROM list_tasks WHERE board_id = ?",
                    TaskReadModelRowMapper::toSummary,
                    boardId.value()
            );
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<TaskReadModel> retrieveTask(TaskId taskId) {
        try {
            return database.queryOne(
                    "SELECT * FROM task_details WHERE id = ?",
                    TaskReadModelRowMapper::toReadModel,
                    taskId.value()
            );
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }
}
