package fr.esgi.fx.kanban.infrastructure.user.repositories.queryrepository;

import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;

import javax.sql.DataSource;
import javax.xml.crypto.Data;
import java.util.Optional;

public class H2UserQueryRepository implements UserQueryRepository {
    private final JdbcTemplate database;

    public H2UserQueryRepository(DataSource pool) {
        this.database = new JdbcTemplate(pool);
    }

    @Override
    public Optional<UserReadModel> retreiveUser(UserId id) {
        return database.queryOne(
                "SELECT * FROM v_user_details WHERE id = ?",
                (rs) -> {
                    return new UserReadModel(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("created_at"),
                            rs.getString("last_modified_at")
                    );
                },
                id.value()
        );
    }
}
