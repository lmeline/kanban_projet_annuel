package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.user.InMemoryUserRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserUpdateInfosCommandHandlerTest {

    private InMemoryUserRepository repository;
    private UserUpdateInfosCommandHandler handler;
    private User user;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        handler = new UserUpdateInfosCommandHandler(repository);

        user = repository.add(User.create(
                UserName.fromString("johndoe"),
                Email.fromString("john@doe.com"),
                HashedPassword.fromString("hash")
        ));
    }

    @Test
    @DisplayName("Should update info successfully")
    void shouldUpdateInfo() {
        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.getId(),
                UserName.fromString("janedoe"),
                Email.fromString("jane@doe.com")
        );

        UserSummary summary = handler.handle(command);

        assertEquals("janedoe", summary.userName());
        assertEquals("jane@doe.com", summary.email());

        User updatedUser = repository.findUserById(user.getId()).orElseThrow();
        assertEquals("janedoe", updatedUser.getUserName().value());
        assertEquals("jane@doe.com", updatedUser.getEmail().value());
    }

    @Test
    @DisplayName("Should throw UserNameAlreadyTaken when taken by another user")
    void shouldThrowWhenUserNameTaken() {
        repository.add(User.create(
                UserName.fromString("taken"),
                Email.fromString("other@mail.com"),
                HashedPassword.fromString("hash")
        ));

        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.getId(),
                UserName.fromString("taken"),
                Email.fromString("john@doe.com")
        );

        assertThrows(UserException.UserNameAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should NOT throw when username is same as current user")
    void shouldNotThrowWhenUserNameIsSelf() {
        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.getId(),
                UserName.fromString("johndoe"), // same
                Email.fromString("new@mail.com")
        );

        assertDoesNotThrow(() -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw EmailAlreadyTaken when taken by another user")
    void shouldThrowWhenEmailTaken() {
        repository.add(User.create(
                UserName.fromString("other"),
                Email.fromString("taken@mail.com"),
                HashedPassword.fromString("hash")
        ));

        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.getId(),
                UserName.fromString("johndoe"),
                Email.fromString("taken@mail.com")
        );

        assertThrows(UserException.EmailAlreadyTaken.class, () -> handler.handle(command));
    }
}
