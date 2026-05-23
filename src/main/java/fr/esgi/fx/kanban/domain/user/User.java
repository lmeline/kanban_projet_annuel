package fr.esgi.fx.kanban.domain.user;

import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import lombok.Getter;

import java.util.Objects;

/**
 * Aggregate root representing a User.
 * Maintains the consistency of user profile, credentials, and identity.
 */
@Getter
public class User {
    private final UserId id;
    private UserName userName;
    private Email email;
    private HashedPassword password;
    private TimeStamps timeStamps;

    /**
     * Private constructor used by static factory methods.
     */
    private User(
        UserId id,
        UserName userName,
        Email email,
        HashedPassword password,
        TimeStamps timeStamps
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.userName = Objects.requireNonNull(userName, "userName");
        this.email = Objects.requireNonNull(email, "email");
        this.password = Objects.requireNonNull(password, "password");
        this.timeStamps = Objects.requireNonNull(timeStamps, "timeStamps");
    }

    /**
     * Creates a new User instance for registration.
     * Initializes creation timestamps and sets ID to null (to be generated).
     *
     * @param userName The initial display name.
     * @param email    The unique contact email.
     * @param password The initial hashed password.
     * @return A new User instance.
     */
    public static User create(
        UserName userName,
        Email email,
        HashedPassword password
    ) {
        return new User(
            UserId.generate(),
            userName,
            email,
            password,
            TimeStamps.create()
        );
    }

    /**
     * Restores an existing User from persistence.
     * Used by infrastructure mappers to rebuild the aggregate state.
     *
     * @param id         Existing identity.
     * @param userName   Stored display name.
     * @param email      Stored email.
     * @param password   Stored hashed password.
     * @param timeStamps Stored audit info.
     * @return A restored User instance.
     */
    public static User restore(
        UserId id,
        UserName userName,
        Email email,
        HashedPassword password,
        TimeStamps timeStamps
    ) {
        return new User(id, userName, email, password, timeStamps);
    }

    /**
     * Updates the user's password.
     *
     * @param newPassword The new hashed password.
     */
    public void updatePassword(HashedPassword newPassword) {
        this.password = newPassword;
        updateTimeStamps();
    }

    /**
     * Updates the user's display name.
     *
     * @param userName The new username.
     */
    public void updateUserName(UserName userName) {
        this.userName = userName;
        updateTimeStamps();
    }

    /**
     * Updates the user's contact email.
     *
     * @param email The new email address.
     */
    public void updateEmail(Email email) {
        this.email = email;
        updateTimeStamps();
    }

    /**
     * Refreshes the update timestamp of the aggregate.
     */
    private void updateTimeStamps() {
        this.timeStamps = this.timeStamps.update();
    }

    /**
     * Equality is defined by identity (the aggregate id), not by state.
     * Two users sharing the same id are considered equal regardless of their other fields.
     * Transient users (id == null) are never equal to anything but themselves by reference,
     * because their identity has not yet been established.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        if (id == null || user.id == null) return false;
        return id.equals(user.id);
    }

    /**
     * Hash code derived from the aggregate id only, consistent with equals.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
