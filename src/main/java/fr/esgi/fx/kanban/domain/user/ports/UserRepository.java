package fr.esgi.fx.kanban.domain.user.ports;

import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.util.Optional;

/**
 * Port for persisting and retrieving {@link User} aggregates on the write side.
 * Implementations live in the infrastructure layer.
 */
public interface UserRepository {

    /**
     * Persists a new user. The aggregate's identity must already be assigned by the domain.
     *
     * @param newUser the aggregate to add.
     */
    void add(User newUser) throws UserException.RepositoryFailure;

    /**
     * Retrieves a User by their identity.
     *
     * @param id the user identity.
     * @return the aggregate if found, empty otherwise.
     */
    Optional<User> findById(UserId id) throws UserException.RepositoryFailure;

    /**
     * Retrieves a User by their unique username.
     */
    Optional<User> findByUsername(UserName username) throws UserException.RepositoryFailure;

    /**
     * Retrieves a User by their unique email address.
     */
    Optional<User> findByEmail(Email email) throws UserException.RepositoryFailure;

    /**
     * Persists changes applied to an existing User aggregate.
     */
    void save(User user) throws UserException.RepositoryFailure;

    /**
     * Permanently removes a user from the system.
     */
    void delete(UserId userId) throws UserException.RepositoryFailure;
}
