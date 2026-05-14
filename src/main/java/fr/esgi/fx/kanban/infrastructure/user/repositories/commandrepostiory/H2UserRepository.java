package fr.esgi.fx.kanban.infrastructure.user.repositories.commandrepostiory;

import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;

import javax.sql.DataSource;
import java.util.Optional;

public class H2UserRepository implements UserRepository {
    private final JdbcTemplate database;

    public H2UserRepository(DataSource pool) {
        this.database = new JdbcTemplate(pool);
    }

    @Override
    public User add(User newUser) {
        try {
            Long generatedId = database.insert(
                    "INSERT INTO users (username, email, password_hash, created_at, last_modified_at) VALUES (?,?,?,?,?);",
                    newUser.getUserName().value(),
                    newUser.getEmail().value(),
                    newUser.getPassword().value(),
                    newUser.getTimeStamps().createdAt(),
                    newUser.getTimeStamps().updatedAt()
            );

            return User.restore(
                    new UserId(generatedId),
                    newUser.getUserName(),
                    newUser.getEmail(),
                    newUser.getPassword(),
                    newUser.getTimeStamps()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }

    }

    @Override
    public Optional<User> findUserByUsername(UserName username) {
        try {
            return database.queryOne(
                    """
                        SELECT id, username, email, password_hash, created_at, last_modified_at
                        FROM users WHERE username = ?;
                        """,
                    UserRowMapper::toAggregate,
                    username.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findUserById(UserId id) {
        try {
            return database.queryOne(
                """
                    SELECT id, username, email, password_hash, created_at, last_modified_at
                    FROM users WHERE id = ?;
                    """,
                UserRowMapper::toAggregate,
                id.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findUserByEmail(Email email) {
        return database.queryOne(
                """
                    SELECT id, username, email, password_hash, created_at, last_modified_at
                    FROM users WHERE email = ?;
                    """,
                UserRowMapper::toAggregate,
                email.value()
        );
    }

    @Override
    public void save(User user) {
        try {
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
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public void delete(UserId userId) {
        try {
            database.update(
                    "DELETE FROM users WHERE id = ?",
                    userId.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }

    }
}
