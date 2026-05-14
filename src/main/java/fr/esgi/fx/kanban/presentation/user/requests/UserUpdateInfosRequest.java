package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import java.util.HashMap;
import java.util.Map;

public record UserUpdateInfosRequest(
        @NotNull
        @NotBlank
        String userName,
        @NotNull
        @NotBlank
        String email

) {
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

        return errors;
    }

    public UserUpdateInfosCommand toCommand(Long userId) {
        return new UserUpdateInfosCommand(
                UserId.fromLong(userId),
                UserName.fromString(userName),
                Email.fromString(email)
        );
    }
}
