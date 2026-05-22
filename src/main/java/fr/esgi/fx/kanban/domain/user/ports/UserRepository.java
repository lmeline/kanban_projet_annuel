package fr.esgi.fx.kanban.domain.user.ports;

import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import java.util.Optional;

/**
 * Port for persisting and retrieving User aggregates.
 * Defines the contract for the Write side of the User context.
 */
public interface UserRepository {
    /**
     * Persists a new user in the system. The aggregate's identity must already
     * be set by the caller (generated via {@code IdGenerator}).
     *
     * @param newUser The aggregate to add.
     */
    void add(User newUser);

    /**
     * Finds a user by their unique username.
     * 
     * @param username The username to search for.
     * @return An Optional containing the User if found.
     */
    Optional<User> findUserByUsername(UserName username);

    /**
     * Finds a user by their unique identity.
     * 
     * @param id The user ID.
     * @return An Optional containing the User if found.
     */
    Optional<User> findUserById(UserId id);

    /**
     * Finds a user by their unique email address.
     * 
     * @param email The email to search for.
     * @return An Optional containing the User if found.
     */
    Optional<User> findUserByEmail(Email email);

    /**
     * Updates an existing user's state.
     * 
     * @param user The user aggregate to save.
     */
    void save(User user);

    /**
     * Permanently removes a user from the system.
     * 
     * @param userId The ID of the user to delete.
     */
    void delete(UserId userId);
}
