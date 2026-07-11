package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.user.FakePasswordHasher;
import fr.esgi.fx.kanban.application.user.InMemoryUserRepository;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserChangePasswordCommandHandlerTest {

    private InMemoryUserRepository repository;
    private FakePasswordHasher passwordHasher;
    private UserChangePasswordCommandHandler handler;
    private User user;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        passwordHasher = new FakePasswordHasher();
        handler = new UserChangePasswordCommandHandler(repository, passwordHasher);

        user = User.create(
                UserName.fromString("johndoe"),
                Email.fromString("john@doe.com"),
                passwordHasher.hash(RawPassword.fromString("OldPass1!"))
        );
        repository.add(user);
    }

    @Test
    @DisplayName("Should change password successfully")
    void shouldChangePassword() {
        UserChangePasswordCommand command = new UserChangePasswordCommand(
                user.id(),
                new PlainPassword("OldPass1!"),
                RawPassword.fromString("NewPass1!")
        );

        handler.handle(command);

        User updatedUser = repository.findById(user.id()).orElseThrow();
        assertTrue(passwordHasher.matches(RawPassword.fromString("NewPass1!"), updatedUser.password()));
    }

    @Test
    @DisplayName("Should throw NotFound for non-existent user")
    void shouldThrowNotFound() {
        UserChangePasswordCommand command = new UserChangePasswordCommand(
                UserId.generate(),
                new PlainPassword("any"),
                RawPassword.fromString("NewPass1!")
        );

        assertThrows(UserException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw InvalidCredentials for wrong current password")
    void shouldThrowInvalidCredentials() {
        UserChangePasswordCommand command = new UserChangePasswordCommand(
                user.id(),
                new PlainPassword("WrongPass"),
                RawPassword.fromString("NewPass1!")
        );

        assertThrows(UserException.InvalidCredentials.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw IdenticalPassword for same password")
    void shouldThrowIdenticalPassword() {
        UserChangePasswordCommand command = new UserChangePasswordCommand(
                user.id(),
                new PlainPassword("OldPass1!"),
                RawPassword.fromString("OldPass1!")
        );

        assertThrows(UserException.IdenticalPassword.class, () -> handler.handle(command));
    }
}
