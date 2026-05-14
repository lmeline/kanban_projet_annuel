package fr.esgi.fx.kanban.infrastructure.user.repositories.queryrepository;

import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;

import javax.sql.DataSource;
import java.util.Optional;

/**
 * H2 Implementation of the UserQueryRepository port for query-side operations.
 * Optimized for performance by using specific projections or views.
 */
public class H2UserQueryRepository implements UserQueryRepository {
    private final JdbcTemplate database;

    /**
     * Constructs the query repository.
     * 
     * @param pool Shared connection pool.
     */
    public H2UserQueryRepository(DataSource pool) {
        this.database = new JdbcTemplate(pool);
    }

    /**
     * Retrieves an optimized read model from the 'v_user_details' view.
     * 
     * @param id The user ID.
     * @return Optional containing the ReadModel.
     * @throws UserException.RepositoryFailure if the query fails.
     */
    @Override
    public Optional<UserReadModel> retrieveUser(UserId id) {
        try {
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
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }
}
