package fr.esgi.fx.kanban.infrastructure.shared.persistence;

import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;

public abstract class H2Repository {
    protected final JdbcTemplate database;

    public H2Repository(JdbcTemplate database) {
        this.database = database;
    }
}
