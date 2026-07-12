package fr.esgi.fx.kanban.domain.user.exceptions;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserException Unit Tests")
class UserExceptionTest {

    @Test
    @DisplayName("Should build NotFound exception message with UserId, Email or UserName")
    void shouldBuildNotFoundMessage() {
        UserId userId = UserId.generate();
        UserException.NotFound ex1 = new UserException.NotFound(userId);
        assertTrue(ex1.getMessage().contains(userId.value().toString()));

        Email email = Email.fromString("test@user.com");
        UserException.NotFound ex2 = new UserException.NotFound(email);
        assertTrue(ex2.getMessage().contains(email.value()));

        UserName userName = UserName.fromString("bob");
        UserException.NotFound ex3 = new UserException.NotFound(userName);
        assertTrue(ex3.getMessage().contains(userName.value()));
    }

    @Test
    @DisplayName("Should build RepositoryFailure message and retain cause")
    void shouldBuildRepositoryFailure() {
        RuntimeException cause = new RuntimeException("DB error");
        UserException.RepositoryFailure ex = new UserException.RepositoryFailure(cause);
        assertTrue(ex.getMessage().contains("DB error"));
        assertEquals(cause, ex.getCause());
    }

    @Test
    @DisplayName("Should build IdenticalPassword exception")
    void shouldBuildIdenticalPassword() {
        UserException.IdenticalPassword ex = new UserException.IdenticalPassword();
        assertEquals("Le nouveau mot de passe doit être différent de l'actuel", ex.getMessage());
    }

    @Test
    @DisplayName("Should build InvalidCredentials exception")
    void shouldBuildInvalidCredentials() {
        UserException.InvalidCredentials ex = new UserException.InvalidCredentials();
        assertEquals("Identifiants incorrects", ex.getMessage());
    }
}
