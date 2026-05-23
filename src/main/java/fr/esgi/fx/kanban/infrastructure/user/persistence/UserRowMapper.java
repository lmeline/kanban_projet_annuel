package fr.esgi.fx.kanban.infrastructure.user.persistence;

import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;
import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Utility class to map JDBC ResultSet rows to Domain entities.
 * Decouples the database schema from the Domain Aggregate structure.
 */
public class UserRowMapper {
    /**
     * Maps a single row from the ResultSet to a User aggregate.
     * Uses the User.restore factory method for proper domain recreation.
     * 
     * @param rs The active ResultSet.
     * @return A rebuilt User aggregate.
     * @throws SQLException if a column is missing or data conversion fails.
     */
    public static User toAggregate(ResultSet rs) throws SQLException {
        return User.restore(
                UserId.fromLong(rs.getLong("id")),
                new UserName(rs.getString("username")),
                new Email(rs.getString("email")),
                new HashedPassword(rs.getString("password_hash")),
                new TimeStamps(
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("last_modified_at").toLocalDateTime()
                )
        );
    }

    /**
     * Maps a single row from the ResultSet to a User read model.
     *
     * @param rs The active ResultSet.
     * @return A User projection.
     * @throws SQLException if a column is missing or data conversion fails.
     */
    public static UserReadModel toReadModel(ResultSet rs) throws SQLException {
        return new UserReadModel(
                Identifier.fromLong(rs.getLong("id")).toString(),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("created_at"),
                rs.getString("last_modified_at")
        );
    }
}
