package fr.esgi.fx.kanban.presentation.user.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommand;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.presentation.user.exceptions.UserValidationException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;

public record UserRegisterRequest(
    @NotNull
    @NotBlank(message = "L'email est obligatoire")
    String email,

    @JsonProperty("username")
    @NotBlank(message = "Le pseudo d'utilisateur est obligatoire")
    String userName,

    @NotNull
    @NotBlank(message = "Le mot de passe est obligatoire")
    String password,

    @NotNull
    @NotBlank(message = "Le mot de passe est obligatoire")
    String passwordConfirmation
) {

    public UserRegisterCommand toCommand() {
        if (!password.equals(passwordConfirmation)) {
            throw new UserValidationException.PasswordConfirmationDoesNotMatch();
        }

        return new UserRegisterCommand(
            UserName.fromString(userName),
            Email.fromString(email),
            RawPassword.fromString(password)
        );
    }
}
