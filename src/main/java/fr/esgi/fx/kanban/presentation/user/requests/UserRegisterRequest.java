package fr.esgi.fx.kanban.presentation.user.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;

public record UserRegisterRequest(
    @NotNull
    @NotBlank(message = "L'email est obligatoire")
    @jakarta.validation.constraints.Email(message = "Email Invalide")
    String email,
    @NotNull
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit faire au moins 8 caractères")
    String password,
    @JsonProperty("username")
    @NotBlank(message = "Le pseudo d'utilisateur est obligatoire")
    String userName
) {

    public UserRegisterCommand toCommand() {
        return new UserRegisterCommand(
            new UserName(userName),
            new Email(this.email),
            new RawPassword(this.password)
        );
    }
}
