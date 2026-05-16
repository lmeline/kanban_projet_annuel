package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.user.FakePasswordHasher;
import fr.esgi.fx.kanban.application.user.InMemoryUserRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserLoginCommandHandlerTest {

    private InMemoryUserRepository repository;
    private FakePasswordHasher passwordHasher;
    private UserLoginCommandHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        passwordHasher = new FakePasswordHasher();
        handler = new UserLoginCommandHandler(passwordHasher, repository);
    }

    @Test
    @DisplayName("Should return UserSummary when credentials are correct")
    void shouldLoginSuccessfully() {
        UserName userName = UserName.fromString("johndoe");
        HashedPassword hashed = passwordHasher.hash(null); // Just to get a hash format
        // Actually FakePasswordHasher hashes based on RawPassword value
        HashedPassword actualHash = HashedPassword.fromString("hashed:Abcdef1!");
        
        repository.add(User.create(userName, Email.fromString("john@doe.com"), actualHash));

        UserLoginCommand command = new UserLoginCommand(userName, new PlainPassword("Abcdef1!"));

        UserSummary summary = handler.handle(command);

        assertNotNull(summary);
        assertEquals("johndoe", summary.userName());
        assertEquals("john@doe.com", summary.email());
    }

    @Test
    @DisplayName("Should throw NotFound when username does not exist")
    void shouldThrowNotFound() {
        UserLoginCommand command = new UserLoginCommand(UserName.fromString("unknown"), new PlainPassword("any"));

        assertThrows(UserException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw InvalidCredentials when password is wrong")
    void shouldThrowInvalidCredentials() {
        UserName userName = UserName.fromString("johndoe");
        repository.add(User.create(userName, Email.fromString("john@doe.com"), HashedPassword.fromString("hashed:correct")));

        UserLoginCommand command = new UserLoginCommand(userName, new PlainPassword("wrong"));

        assertThrows(UserException.InvalidCredentials.class, () -> handler.handle(command));
    }
}
