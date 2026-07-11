package fr.esgi.fx.kanban.domain.user;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private final UserName userName = UserName.fromString("johndoe");
    private final Email email = Email.fromString("john@doe.com");
    private final HashedPassword password = HashedPassword.fromString("hashed_pwd");

    @Test
    @DisplayName("User.create() should initialize user correctly with null ID")
    void shouldCreateNewUser() {
        User user = User.create(userName, email, password);

        assertNotNull(user.id());;
        assertEquals(userName, user.userName());
        assertEquals(email, user.email());
        assertEquals(password, user.password());
    }

    @Test
    @DisplayName("User.restore() should restore existing user state")
    void shouldRestoreUser() {
        User user = User.create(userName, email, password);
        UserId id = user.id();
        User restoredUser = User.restore(id, userName, email, password);

        assertEquals(id, restoredUser.id());
        assertEquals(userName, restoredUser.userName());
        assertEquals(email, restoredUser.email());
        assertEquals(password, restoredUser.password());

    }

    @Test
    @DisplayName("updatePassword() should change password")
    void shouldUpdatePassword() throws InterruptedException {
        User user = User.create(userName, email, password);
        HashedPassword newPwd = HashedPassword.fromString("new_hashed");

        Thread.sleep(10);
        user.updatePassword(newPwd);

        assertEquals(newPwd, user.password());;
    }

    @Test
    @DisplayName("updateUserName() should change username")
    void shouldUpdateUserName() throws InterruptedException {
        User user = User.create(userName, email, password);
        UserName newName = UserName.fromString("janedoe");

        Thread.sleep(10);
        user.updateUserName(newName);

        assertEquals(newName, user.userName());;
    }

    @Test
    @DisplayName("updateEmail() should change email")
    void shouldUpdateEmail() throws InterruptedException {
        User user = User.create(userName, email, password);
        Email newEmail = Email.fromString("jane@doe.com");

        Thread.sleep(10);
        user.updateEmail(newEmail);

        assertEquals(newEmail, user.email());
    }

    @Test
    @DisplayName("equals() and hashCode() should be based on ID identity")
    void shouldRespectIdentityEquality() {

        User user1 = User.create(userName, email, password);
        User user2 = User.create(userName, email, password);

        // Different ID -> Not Equal
        assertNotEquals(user1, user2);
        assertNotEquals(user1.hashCode(), user2.hashCode());
    }
}
