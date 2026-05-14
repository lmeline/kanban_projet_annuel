package fr.esgi.fx.kanban.presentation.user.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommand;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object for user registration requests.
 * Carries raw input and performs preliminary validation using domain rules.
 */
public record UserRegisterRequest(
    String email,

    @JsonProperty("username")
    String userName,

    String password,

    String passwordConfirmation
) {

    /**
     * Validates the request fields by attempting to construct domain value objects.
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
            Email.fromString(email);
        } catch (EmailException e) {
            errors.put("email", e.getMessage());
        }

        try {
            RawPassword.fromString(password);
        } catch (PasswordException e) {
            errors.put("password", e.getMessage());
        }

        if (password != null && !password.equals(passwordConfirmation)) {
            errors.put("passwordConfirmation", "La confirmation ne correspond pas");
        }

        return errors;
    }

    /**
     * Transforms the request into an application-level command.
     * 
     * @return A UserRegisterCommand.
     */
    public UserRegisterCommand toCommand() {
        return new UserRegisterCommand(
            UserName.fromString(userName),
            Email.fromString(email),
            RawPassword.fromString(password)
        );
    }
}
