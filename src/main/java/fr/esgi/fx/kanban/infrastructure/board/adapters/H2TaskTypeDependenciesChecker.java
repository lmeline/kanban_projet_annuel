package fr.esgi.fx.kanban.infrastructure.board.adapters;

import fr.esgi.fx.kanban.application.board.ports.TaskTypeDependenciesChecker;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

public final class H2TaskTypeDependenciesChecker extends H2Repository implements TaskTypeDependenciesChecker {

    public H2TaskTypeDependenciesChecker(JdbcTemplate database) {
        super(database);
    }

    @Override
    public boolean hasDependencies(TaskTypeId taskTypeId) {
        return database.queryOne(
                "SELECT EXISTS(SELECT 1 FROM tasks WHERE task_type_id = ?)",
                rs -> rs.getBoolean(1),
                taskTypeId.toLong()
        ).orElse(false);
    }
}
