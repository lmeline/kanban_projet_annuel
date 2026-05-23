package fr.esgi.fx.kanban.infrastructure.user.persistence;

import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.Optional;

public class H2UserRepository extends H2Repository implements UserRepository {

    public H2UserRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public void add(User newUser) {
        try {
            database.update(
                    "INSERT INTO users (id, username, email, password_hash, created_at, last_modified_at) VALUES (?, ?, ?, ?, ?, ?)",
                    newUser.getId().toLong(),
                    newUser.getUserName().value(),
                    newUser.getEmail().value(),
                    newUser.getPassword().value(),
                    newUser.getTimeStamps().createdAt(),
                    newUser.getTimeStamps().updatedAt()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findById(UserId id) {
        try {
            return database.queryOne(
                    "SELECT id, username, email, password_hash, created_at, last_modified_at FROM users WHERE id = ?",
                    UserRowMapper::toAggregate,
                    id.toLong()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }

    @Override
    public Optional<User> findByUsername(UserName username) {
        try {
            return database.queryOne(
                    "SELECT id, username, email, password_hash, created_at, last_modified_at FROM users WHERE username = ?",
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
                    "SELECT id, username, email, password_hash, created_at, last_modified_at FROM users WHERE email = ?",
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
                    "UPDATE users SET username = ?, email = ?, password_hash = ?, last_modified_at = ? WHERE id = ?",
                    user.getUserName().value(),
                    user.getEmail().value(),
                    user.getPassword().value(),
                    user.getTimeStamps().updatedAt(),
                    user.getId().toLong()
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
                    userId.toLong()
            );
        } catch (DatabaseException e) {
            throw new UserException.RepositoryFailure(e);
        }
    }
}
