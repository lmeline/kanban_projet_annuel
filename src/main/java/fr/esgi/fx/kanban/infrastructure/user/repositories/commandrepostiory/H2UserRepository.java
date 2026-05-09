package fr.esgi.fx.kanban.infrastructure.user.repositories.commandrepostiory;

import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;

import javax.sql.DataSource;
import java.util.Optional;

public class H2UserRepository implements UserRepository {
    private final JdbcTemplate database;

    public H2UserRepository(DataSource pool) {
        this.database = new JdbcTemplate(pool);
    }

    @Override
    public User add(User newUser) {

        Long generatedId = database.insert(
            "INSERT INTO users (username, email, password_hash, created_at, last_modified_at) VALUES (?,?,?,?,?);",
            newUser.getUserName().value(),
            newUser.getEmail().value(),
            newUser.getPassword().value(),
            newUser.getTimeStamps().createdAt(),
            newUser.getTimeStamps().updatedAt()
        );

        return new User(
            new UserId(generatedId),
            newUser.getUserName(),
            newUser.getEmail(),
            newUser.getPassword(),
            newUser.getTimeStamps()
        );
    }

    @Override
    public Optional<User> findUserByUsername(UserName username) {
        return database.queryOne(
            """
                SELECT id, username, email, password_hash, created_at, last_modified_at
                FROM users WHERE username = ?;
                """,
                UserRowMapper::toAggregate,
                username.value()
        );
    }

    @Override
    public Optional<User> findUserById(UserId id) {
        return database.queryOne(
                """
                    SELECT id, username, email, password_hash, created_at, last_modified_at
                    FROM users WHERE id = ?;
                    """,
                UserRowMapper::toAggregate,
                id.value()
        );
    }

    @Override
    public void save(User user) {
        database.update(
            """
                UPDATE users
                SET username = ?,
                    email = ?,
                    password_hash = ?,
                    last_modified_at = ?
                WHERE id = ?
                """,
            user.getUserName().value(),
            user.getEmail().value(),
            user.getPassword().value(),
            user.getTimeStamps().updatedAt(),
            user.getId().value()
        );
    }

    @Override
    public void delete(UserId userId) {
    }
}
