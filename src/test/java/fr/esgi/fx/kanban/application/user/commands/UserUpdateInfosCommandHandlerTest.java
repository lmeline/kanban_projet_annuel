package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.user.InMemoryUserRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserUpdateInfosCommandHandlerTest {

    private InMemoryUserRepository repository;
    private UserUpdateInfosCommandHandler handler;
    private User user;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        handler = new UserUpdateInfosCommandHandler(repository);

        user = User.create(
                UserName.fromString("johndoe"),
                Email.fromString("john@doe.com"),
                HashedPassword.fromString("hash")
        );
        repository.add(user);
    }

    @Test
    @DisplayName("Should update info successfully")
    void shouldUpdateInfo() {
        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.id(),
                UserName.fromString("janedoe"),
                Email.fromString("jane@doe.com")
        );

        UserReadModel summary = handler.handle(command);;

        assertEquals("janedoe", summary.userName());
        assertEquals("jane@doe.com", summary.email());

        User updatedUser = repository.findById(user.id()).orElseThrow();
        assertEquals("janedoe", updatedUser.userName().value());
        assertEquals("jane@doe.com", updatedUser.email().value());;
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
                user.id(),
                UserName.fromString("taken"),
                Email.fromString("john@doe.com")
        );

        assertThrows(UserException.UserNameAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should NOT throw when username is same as current user")
    void shouldNotThrowWhenUserNameIsSelf() {
        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.id(),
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
                user.id(),
                UserName.fromString("johndoe"),
                Email.fromString("taken@mail.com")
        );

        assertThrows(UserException.EmailAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should NOT throw UserNameAlreadyTaken when the existing user returned by the repo is equal to the target user")
    void shouldNotThrowWhenExistingUserNameIsSameUserEntity() {
        UserRepository repoStub = new UserRepository() {
            @Override public void add(User u) {}
            @Override public void save(User u) {}
            @Override public void delete(UserId id) {}
            @Override public Optional<User> findById(UserId id) { return Optional.of(user); }
            @Override public Optional<User> findByUsername(UserName n) { return Optional.of(user); }
            @Override public Optional<User> findByEmail(Email e) { return Optional.empty(); }
        };
        UserUpdateInfosCommandHandler handlerWithStub = new UserUpdateInfosCommandHandler(repoStub);

        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.id(),
                UserName.fromString("newusername"),
                user.email()
        );

        assertDoesNotThrow(() -> handlerWithStub.handle(command));
    }

    @Test
    @DisplayName("Should NOT throw EmailAlreadyTaken when the existing user returned by the repo is equal to the target user")
    void shouldNotThrowWhenExistingEmailIsSameUserEntity() {
        UserRepository repoStub = new UserRepository() {
            @Override public void add(User u) {}
            @Override public void save(User u) {}
            @Override public void delete(UserId id) {}
            @Override public Optional<User> findById(UserId id) { return Optional.of(user); }
            @Override public Optional<User> findByUsername(UserName n) { return Optional.empty(); }
            @Override public Optional<User> findByEmail(Email e) { return Optional.of(user); }
        };
        UserUpdateInfosCommandHandler handlerWithStub = new UserUpdateInfosCommandHandler(repoStub);

        UserUpdateInfosCommand command = new UserUpdateInfosCommand(
                user.id(),
                user.userName(),
                Email.fromString("newemail@doe.com")
        );

        assertDoesNotThrow(() -> handlerWithStub.handle(command));
    }
}
