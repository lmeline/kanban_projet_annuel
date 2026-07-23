package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.user.InMemoryUserRepository;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserDeleteAccountCommandHandlerTest {

    private InMemoryUserRepository repository;
    private UserDeleteAccountCommandHandler handler;
    private User user;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        handler = new UserDeleteAccountCommandHandler(repository, userId -> false);

        user = User.create(
                UserName.fromString("johndoe"),
                Email.fromString("john@doe.com"),
                HashedPassword.fromString("hash")
        );
        repository.add(user);
    }

    @Test
    @DisplayName("Should delete account successfully")
    void shouldDeleteAccount() {
        UserDeleteAccountCommand command = new UserDeleteAccountCommand(user.id());

        handler.handle(command);

        assertTrue(repository.findById(user.id()).isEmpty());
    }

    @Test
    @DisplayName("Should throw NotFound for non-existent user")
    void shouldThrowNotFound() {
        UserDeleteAccountCommand command = new UserDeleteAccountCommand(UserId.generate());

        assertThrows(UserException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should refuse deletion when the user still owns a board")
    void shouldRefuseWhenUserOwnsBoard() {
        handler = new UserDeleteAccountCommandHandler(repository, userId -> true);
        UserDeleteAccountCommand command = new UserDeleteAccountCommand(user.id());

        assertThrows(UserException.OwnsBoards.class, () -> handler.handle(command));
        assertTrue(repository.findById(user.id()).isPresent());
    }
}
