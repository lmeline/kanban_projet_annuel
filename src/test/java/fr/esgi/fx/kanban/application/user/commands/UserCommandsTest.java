package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Commands Unit Tests")
class UserCommandsTest {

    @Test
    @DisplayName("Should test UserChangePasswordCommand correctly")
    void testUserChangePasswordCommand() {
        UserId userId = UserId.generate();
        PlainPassword currentPassword = new PlainPassword("OldPass1!");
        RawPassword newPassword = RawPassword.fromString("NewPass1!");

        UserChangePasswordCommand command = new UserChangePasswordCommand(userId, currentPassword, newPassword);

        assertEquals(userId, command.userId());
        assertEquals(currentPassword, command.currentPassword());
        assertEquals(newPassword, command.newPassword());

        UserChangePasswordCommand copy = new UserChangePasswordCommand(userId, currentPassword, newPassword);
        assertEquals(command, copy);
        assertEquals(command.hashCode(), copy.hashCode());
        assertNotNull(command.toString());
    }

    @Test
    @DisplayName("Should test UserDeleteAccountCommand correctly")
    void testUserDeleteAccountCommand() {
        UserId userId = UserId.generate();

        UserDeleteAccountCommand command = new UserDeleteAccountCommand(userId);

        assertEquals(userId, command.userId());

        UserDeleteAccountCommand copy = new UserDeleteAccountCommand(userId);
        assertEquals(command, copy);
        assertEquals(command.hashCode(), copy.hashCode());
        assertNotNull(command.toString());
    }

    @Test
    @DisplayName("Should test UserLoginCommand correctly")
    void testUserLoginCommand() {
        UserName userName = UserName.fromString("johndoe");
        PlainPassword password = new PlainPassword("Abcdef1!");

        UserLoginCommand command = new UserLoginCommand(userName, password);

        assertEquals(userName, command.username());
        assertEquals(password, command.password());

        UserLoginCommand copy = new UserLoginCommand(userName, password);
        assertEquals(command, copy);
        assertEquals(command.hashCode(), copy.hashCode());
        assertNotNull(command.toString());
    }

    @Test
    @DisplayName("Should test UserRegisterCommand correctly")
    void testUserRegisterCommand() {
        UserName userName = UserName.fromString("johndoe");
        Email email = Email.fromString("john@doe.com");
        RawPassword password = RawPassword.fromString("Abcdef1!");

        UserRegisterCommand command = new UserRegisterCommand(userName, email, password);

        assertEquals(userName, command.userName());
        assertEquals(email, command.email());
        assertEquals(password, command.password());

        UserRegisterCommand copy = new UserRegisterCommand(userName, email, password);
        assertEquals(command, copy);
        assertEquals(command.hashCode(), copy.hashCode());
        assertNotNull(command.toString());
    }

    @Test
    @DisplayName("Should test UserUpdateInfosCommand correctly")
    void testUserUpdateInfosCommand() {
        UserId userId = UserId.generate();
        UserName userName = UserName.fromString("johndoe");
        Email email = Email.fromString("john@doe.com");

        UserUpdateInfosCommand command = new UserUpdateInfosCommand(userId, userName, email);

        assertEquals(userId, command.id());
        assertEquals(userName, command.userName());
        assertEquals(email, command.email());

        UserUpdateInfosCommand copy = new UserUpdateInfosCommand(userId, userName, email);
        assertEquals(command, copy);
        assertEquals(command.hashCode(), copy.hashCode());
        assertNotNull(command.toString());
    }
}
