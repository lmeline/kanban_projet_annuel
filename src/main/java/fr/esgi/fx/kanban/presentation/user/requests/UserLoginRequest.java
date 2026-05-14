package fr.esgi.fx.kanban.presentation.user.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.application.user.commands.userlogin.UserLoginCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object for login requests.
 * Performs basic format validation before attempting authentication.
 */
public record UserLoginRequest (
        @JsonProperty("username")
        String userName,

        @JsonProperty("password")
        String password
) {
    /**
     * Validates input formats for username and password.
     * 
     * @return A map of field names to validation error messages.
     */
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try {
            UserName.fromString(userName);
        } catch (UserNameException e) {
            errors.put("username", e.getMessage());
        }

        try {
            PlainPassword.fromString(password);
        } catch (PasswordException e) {
            errors.put("password", e.getMessage());
        }

        return errors;
    }

    /**
     * Transforms the request into a UserLoginCommand.
     * 
     * @return A UserLoginCommand.
     */
    public UserLoginCommand toCommand() {
        return new UserLoginCommand(
                UserName.fromString(userName),
                PlainPassword.fromString(password)
        );
    }
}
