package fr.esgi.fx.kanban.infrastructure.user.persistence;

import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.queries.SearchUsersQuery;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * H2 Implementation of the UserQueryRepository port for query-side operations.
 * Optimized for performance by using specific projections or views.
 */
public class H2UserQueryRepository extends H2Repository implements UserQueryRepository {

    public H2UserQueryRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public Optional<UserReadModel> retrieveUser(UserId id) {
        try {
            return database.queryOne(
                    "SELECT * FROM v_user_details WHERE id = ?",
                    UserRowMapper::toReadModel,
                    id.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public List<UserReadModel> searchUsers(SearchUsersQuery query) {
        String likeQuery = query.research().value() + "%";
        String baseStatement = "SELECT id, username, email FROM users u";
        String whereStatement = "WHERE (LOWER(u.username) LIKE LOWER(?) OR LOWER(u.email) LIKE LOWER(?))";
        List<Object> params = new ArrayList<>();

        if (query.excludedBoardId().isPresent()) {
            baseStatement += " LEFT JOIN boards_members bm ON u.id = bm.user_id AND bm.board_id = ?";
            whereStatement += " AND bm.user_id IS NULL";
            params.add(query.excludedBoardId().get().value());
        }

        params.add(likeQuery);
        params.add(likeQuery);

        String sql = baseStatement + " " + whereStatement + " ORDER BY u.username LIMIT 10";
        try {
            return database.queryMany(
                    sql,
                    UserRowMapper::toReadModel,
                    params.toArray()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }

    }
}
