package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.user.FakePasswordHasher;
import fr.esgi.fx.kanban.application.user.InMemoryUserRepository;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserRegisterCommandHandlerTest {

    private InMemoryUserRepository repository;
    private FakePasswordHasher passwordHasher;
    private UserRegisterCommandHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        passwordHasher = new FakePasswordHasher();
        handler = new UserRegisterCommandHandler(repository, passwordHasher);
    }

    @Test
    @DisplayName("Should register a new user when data is valid and unique")
    void shouldRegisterUser() {
        UserName userName = UserName.fromString("johndoe");
        Email email = Email.fromString("john@doe.com");
        RawPassword password = RawPassword.fromString("Abcdef1!");
        UserRegisterCommand command = new UserRegisterCommand(userName, email, password);

        handler.handle(command);

        Optional<User> savedUser = repository.findUserByUsername(userName);
        assertTrue(savedUser.isPresent());
        assertEquals(email, savedUser.get().getEmail());
        assertEquals(HashedPassword.fromString("hashed:Abcdef1!"), savedUser.get().getPassword());
    }

    @Test
    @DisplayName("Should throw UserNameAlreadyTaken when username exists")
    void shouldThrowWhenUsernameExists() {
        UserName userName = UserName.fromString("johndoe");
        repository.add(User.create(userName, Email.fromString("other@doe.com"), HashedPassword.fromString("hash")));
        
        UserRegisterCommand command = new UserRegisterCommand(
            userName, 
            Email.fromString("john@doe.com"), 
            RawPassword.fromString("Abcdef1!")
        );

        assertThrows(UserException.UserNameAlreadyTaken.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw EmailAlreadyTaken when email exists")
    void shouldThrowWhenEmailExists() {
        Email email = Email.fromString("john@doe.com");
        repository.add(User.create(UserName.fromString("other"), email, HashedPassword.fromString("hash")));
        
        UserRegisterCommand command = new UserRegisterCommand(
            UserName.fromString("johndoe"), 
            email, 
            RawPassword.fromString("Abcdef1!")
        );

        assertThrows(UserException.EmailAlreadyTaken.class, () -> handler.handle(command));
    }
}
