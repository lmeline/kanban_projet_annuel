package fr.esgi.fx.kanban.infrastructure.user.repositories.commandrepostiory;

import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.entities.User;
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
                new UserId(rs.getLong("id")),
                new UserName(rs.getString("username")),
                new Email(rs.getString("email")),
                new HashedPassword(rs.getString("password_hash")),
                new TimeStamps(
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("last_modified_at").toLocalDateTime()
                )
        );
    }
}
