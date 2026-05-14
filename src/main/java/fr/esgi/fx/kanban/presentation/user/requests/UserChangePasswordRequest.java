package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.userchangepassword.UserChangePasswordCommand;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import java.util.HashMap;
import java.util.Map;

public record UserChangePasswordRequest(
        @NotNull
        @NotBlank
        String currentPassword,

        @NotNull
        @NotBlank
        String newPassword,

        @NotNull
        @NotBlank
        String newPasswordConfirmation
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try {
            PlainPassword.fromString(currentPassword);
        } catch (PasswordException e) {
            errors.put("currentPassword", e.getMessage());
        }

        try {
            RawPassword.fromString(newPassword);
        } catch (PasswordException e) {
            errors.put("newPassword", e.getMessage());
        }

        if (newPassword != null && !newPassword.equals(newPasswordConfirmation)) {
            errors.put("newPasswordConfirmation", "La confirmation ne correspond pas");
        }

        return errors;
    }

    public UserChangePasswordCommand toCommand(Long userId) {
        return new UserChangePasswordCommand(
                UserId.fromLong(userId),
                PlainPassword.fromString(currentPassword),
                RawPassword.fromString(newPassword)
        );
    }
}
