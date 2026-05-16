package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.UserRegisterCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UserRegisterRequestTest {

    @Test
    @DisplayName("validate() should return no errors for valid input")
    void shouldBeValid() {
        UserRegisterRequest request = new UserRegisterRequest(
                "john@doe.com",
                "johndoe",
                "Abcdef1!",
                "Abcdef1!"
        );

        Map<String, String> errors = request.validate();
        assertTrue(errors.isEmpty());
    }

    @Test
    @DisplayName("validate() should catch multiple errors")
    void shouldCatchMultipleErrors() {
        UserRegisterRequest request = new UserRegisterRequest(
                "invalid-email",
                "ab", // too short
                "weak", // too short, no digit, etc.
                "mismatch"
        );

        Map<String, String> errors = request.validate();
        assertTrue(errors.containsKey("email"));
        assertTrue(errors.containsKey("username"));
        assertTrue(errors.containsKey("password"));
        assertTrue(errors.containsKey("passwordConfirmation"));
    }

    @Test
    @DisplayName("toCommand() should create valid command")
    void shouldConvertToCommand() {
        UserRegisterRequest request = new UserRegisterRequest(
                "john@doe.com",
                "johndoe",
                "Abcdef1!",
                "Abcdef1!"
        );

        UserRegisterCommand command = request.toCommand();
        assertEquals("johndoe", command.userName().value());
        assertEquals("john@doe.com", command.email().value());
        assertEquals("Abcdef1!", command.password().value());
    }
}
