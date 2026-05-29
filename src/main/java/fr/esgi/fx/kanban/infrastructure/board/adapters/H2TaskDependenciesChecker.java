package fr.esgi.fx.kanban.infrastructure.board.adapters;

import fr.esgi.fx.kanban.domain.board.ports.TaskDependenciesChecker;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

public final class H2TaskDependenciesChecker extends H2Repository implements TaskDependenciesChecker {

    public H2TaskDependenciesChecker(JdbcTemplate database) {
        super(database);
    }

    @Override
    public boolean taskTypeHasDependencies(TaskTypeId taskTypeId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM tasks WHERE task_type_id = ?)",
                    rs -> rs.getBoolean(1),
                    taskTypeId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new TaskDependenciesChecker.Failed(e);
        }
    }

    @Override
    public boolean columnHasDependencies(ColumnId columnId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM tasks WHERE column_id = ?)",
                    rs -> rs.getBoolean(1),
                    columnId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new TaskDependenciesChecker.Failed(e);
        }
    }
}
