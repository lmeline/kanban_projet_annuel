package fr.esgi.fx.kanban.infrastructure.user.persistence;

import fr.esgi.fx.kanban.application.board.ports.UserExistenceChecker;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.Optional;

public final class H2UserRepository extends H2Repository implements UserRepository, UserExistenceChecker {

    public H2UserRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public void add(User newUser) {
        try {
            database.update(
                    "INSERT INTO users (id, username, email, password_hash) VALUES (?, ?, ?, ?)",
                    newUser.id().value(),
                    newUser.userName().value(),
                    newUser.email().value(),
                    newUser.password().value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findById(UserId id) {
        try {
            return database.queryOne(
                    "SELECT id, username, email, password_hash FROM users WHERE id = ?",
                    UserRowMapper::toAggregate,
                    id.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findByUsername(UserName username) {
        try {
            return database.queryOne(
                    "SELECT id, username, email, password_hash FROM users WHERE username = ?",
                    UserRowMapper::toAggregate,
                    username.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        try {
            return database.queryOne(
                    "SELECT id, username, email, password_hash FROM users WHERE email = ?",
                    UserRowMapper::toAggregate,
                    email.value()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public void save(User user) {
        try {
            database.update(
                    "UPDATE users SET username = ?, email = ?, password_hash = ? WHERE id = ?",
                    user.userName().value(),
                    user.email().value(),
                    user.password().value(),
                    user.id().value()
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

    @Override
    public boolean exists(UserId userId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM users WHERE id = ?)",
                    rs -> rs.getBoolean(1),
                    userId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }

    }
}
