package fr.esgi.fx.kanban.infrastructure.user.repositories.commandrepostiory;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRowMapper {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static User toAggregate(ResultSet rs) throws SQLException {
        return new User(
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
