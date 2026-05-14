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

/**
 * H2 Implementation of the UserRepository port for command-side operations.
 * Uses JDBC and a JdbcTemplate to interact with the H2 relational database.
 */
public class H2UserRepository implements UserRepository {
    private final JdbcTemplate database;

    /**
     * Constructs the repository with a shared connection pool.
     * 
     * @param pool The DataSource (HikariCP) for database connections.
     */
    public H2UserRepository(DataSource pool) {
        this.database = new JdbcTemplate(pool);
    }

    /**
     * Inserts a new user into the 'users' table.
     * 
     * @param newUser The aggregate to persist.
     * @return A restored User instance with the generated database ID.
     * @throws UserException.RepositoryFailure if the SQL insert fails.
     */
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

    /**
     * Retrieves a user by their username for command processing.
     * 
     * @param username Unique username.
     * @return Optional of User.
     */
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

    /**
     * Retrieves a user by their ID for command processing.
     * 
     * @param id Unique identifier.
     * @return Optional of User.
     */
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

    /**
     * Retrieves a user by their email for command processing.
     * 
     * @param email Unique email address.
     * @return Optional of User.
     */
    @Override
    public Optional<User> findUserByEmail(Email email) {
        try {
            return database.queryOne(
                    """
                        SELECT id, username, email, password_hash, created_at, last_modified_at
                        FROM users WHERE email = ?;
                        """,
                    UserRowMapper::toAggregate,
                    email.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    /**
     * Updates an existing user's fields in the database.
     * 
     * @param user The aggregate state to synchronize.
     * @throws UserException.RepositoryFailure if the SQL update fails.
     */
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

    /**
     * Deletes a user from the 'users' table.
     * 
     * @param userId The ID of the user to remove.
     * @throws UserException.RepositoryFailure if the SQL delete fails.
     */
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
