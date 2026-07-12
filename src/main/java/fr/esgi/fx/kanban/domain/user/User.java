package fr.esgi.fx.kanban.domain.user;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.util.Objects;

/**
 * Aggregate root representing a User.
 * Maintains the consistency of user profile, credentials, and identity.
 */
public class User {

    private final UserId id;
    private UserName userName;
    private Email email;
    private HashedPassword password;

    /**
     * Internal constructor for the User aggregate.
     * Enforces non-null on every component.
     */
    private User(UserId id, UserName userName, Email email, HashedPassword password) {
        this.id = Objects.requireNonNull(id, "id");
        this.userName = Objects.requireNonNull(userName, "userName");
        this.email = Objects.requireNonNull(email, "email");
        this.password = Objects.requireNonNull(password, "password");
    }

    /**
     * Creates a new User instance with a freshly generated identity.
     *
     * @param userName The initial display name.
     * @param email    The unique contact email.
     * @param password The initial hashed password.
     * @return A new User instance ready to be persisted.
     */
    public static User create(UserName userName, Email email, HashedPassword password) {
        return new User(UserId.generate(), userName, email, password);
    }

    /**
     * Rehydrates an existing User from persistence.
     * Intended for use by the infrastructure layer (e.g. repositories).
     *
     * @param id       Existing identity.
     * @param userName Stored display name.
     * @param email    Stored email.
     * @param password Stored hashed password.
     * @return A restored User instance.
     */
    public static User restore(UserId id, UserName userName, Email email, HashedPassword password) {
        return new User(id, userName, email, password);
    }

    /** @return The unique identifier of this user. */
    public UserId id() { return this.id; }

    /** @return The current display name. */
    public UserName userName() { return this.userName; }

    /** @return The current contact email. */
    public Email email() { return this.email; }

    /** @return The current hashed password. */
    public HashedPassword password() { return this.password; }

    /*----------------------------------------
        BUSINESS METHODS
     ---------------------------------------*/

    /**
     * Updates the user's password.
     *
     * @param newPassword The new hashed password.
     */
    public void updatePassword(HashedPassword newPassword) {
        this.password = Objects.requireNonNull(newPassword, "newPassword");
    }

    /**
     * Updates the user's display name.
     *
     * @param newUserName The new username.
     */
    public void updateUserName(UserName newUserName) {
        this.userName = Objects.requireNonNull(newUserName, "newUserName");
    }

    /**
     * Updates the user's contact email.
     *
     * @param newEmail The new email address.
     */
    public void updateEmail(Email newEmail) {
        this.email = Objects.requireNonNull(newEmail, "newEmail");
    }

    /**
     * Identity equality: two Users are equal if they share the same ID.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return id.equals(user.id);
    }

    /** @return A hash code based on the user's identity. */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
