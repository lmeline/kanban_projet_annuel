package fr.esgi.fx.kanban.presentation.user.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.application.user.commands.userlogin.UserLoginCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import jakarta.validation.constraints.NotBlank;

public record UserLoginRequest (
        @NotBlank(message = "Le pseudo est obligatoire")
        @JsonProperty("username")
        String userName,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @JsonProperty("password")
        String password
) {
    public UserLoginCommand toCommand() {
        return new UserLoginCommand(
                UserName.fromString(userName),
                PlainPassword.fromString(password)
        );
    }
}
