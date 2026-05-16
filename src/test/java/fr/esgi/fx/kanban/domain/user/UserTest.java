package fr.esgi.fx.kanban.domain.user;

import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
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
    @DisplayName("User.create() should initialize user correctly with null ID and fresh timestamps")
    void shouldCreateNewUser() {
        User user = User.create(userName, email, password);

        assertNull(user.getId());
        assertEquals(userName, user.getUserName());
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getPassword());
        assertNotNull(user.getTimeStamps());
        assertEquals(user.getTimeStamps().createdAt(), user.getTimeStamps().updatedAt());
    }

    @Test
    @DisplayName("User.restore() should restore existing user state")
    void shouldRestoreUser() {
        UserId id = UserId.fromLong(42L);
        TimeStamps ts = TimeStamps.create();
        User user = User.restore(id, userName, email, password, ts);

        assertEquals(id, user.getId());
        assertEquals(userName, user.getUserName());
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getPassword());
        assertEquals(ts, user.getTimeStamps());
    }

    @Test
    @DisplayName("updatePassword() should change password and refresh timestamps")
    void shouldUpdatePassword() throws InterruptedException {
        User user = User.create(userName, email, password);
        TimeStamps oldTs = user.getTimeStamps();
        HashedPassword newPwd = HashedPassword.fromString("new_hashed");

        Thread.sleep(10);
        user.updatePassword(newPwd);

        assertEquals(newPwd, user.getPassword());
        assertTrue(user.getTimeStamps().updatedAt().isAfter(oldTs.updatedAt()));
    }

    @Test
    @DisplayName("updateUserName() should change username and refresh timestamps")
    void shouldUpdateUserName() throws InterruptedException {
        User user = User.create(userName, email, password);
        TimeStamps oldTs = user.getTimeStamps();
        UserName newName = UserName.fromString("janedoe");

        Thread.sleep(10);
        user.updateUserName(newName);

        assertEquals(newName, user.getUserName());
        assertTrue(user.getTimeStamps().updatedAt().isAfter(oldTs.updatedAt()));
    }

    @Test
    @DisplayName("updateEmail() should change email and refresh timestamps")
    void shouldUpdateEmail() throws InterruptedException {
        User user = User.create(userName, email, password);
        TimeStamps oldTs = user.getTimeStamps();
        Email newEmail = Email.fromString("jane@doe.com");

        Thread.sleep(10);
        user.updateEmail(newEmail);

        assertEquals(newEmail, user.getEmail());
        assertTrue(user.getTimeStamps().updatedAt().isAfter(oldTs.updatedAt()));
    }

    @Test
    @DisplayName("equals() and hashCode() should be based on ID identity")
    void shouldRespectIdentityEquality() {
        UserId id1 = UserId.fromLong(1L);
        UserId id2 = UserId.fromLong(2L);

        User user1 = User.restore(id1, userName, email, password, TimeStamps.create());
        User user1SameId = User.restore(id1, UserName.fromString("other"), Email.fromString("other@mail.com"), password, TimeStamps.create());
        User user2 = User.restore(id2, userName, email, password, TimeStamps.create());
        User transient1 = User.create(userName, email, password);
        User transient2 = User.create(userName, email, password);

        // Same ID -> Equal
        assertEquals(user1, user1SameId);
        assertEquals(user1.hashCode(), user1SameId.hashCode());

        // Different ID -> Not Equal
        assertNotEquals(user1, user2);
        assertNotEquals(user1.hashCode(), user2.hashCode());

        // Transient (null ID) -> Only equal to self
        assertNotEquals(transient1, transient2);
        assertEquals(transient1, transient1);
        
        // Transient vs Persistent -> Not Equal
        assertNotEquals(user1, transient1);
    }
}
