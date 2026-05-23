package fr.esgi.fx.kanban.infrastructure.user.persistence;

import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/**
 * Utility class to map JDBC ResultSet rows to Domain entities.
 * Decouples the database schema from the Domain Aggregate structure.
 */
public class UserRowMapper {
    public static User toAggregate(ResultSet rs) throws SQLException {
        return User.restore(
                UserId.fromUuid(rs.getObject("id", UUID.class)),
                new UserName(rs.getString("username")),
                new Email(rs.getString("email")),
                new HashedPassword(rs.getString("password_hash"))
        );
    }

    public static UserReadModel toReadModel(ResultSet rs) throws SQLException {
        return new UserReadModel(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("username"),
                rs.getString("email")
        );
    }
}
