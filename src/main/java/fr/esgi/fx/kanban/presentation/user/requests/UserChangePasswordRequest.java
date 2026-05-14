package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.userchangepassword.UserChangePasswordCommand;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.user.exceptions.UserValidationException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
    public UserChangePasswordCommand toCommand(Long userId) {
        if (!newPassword.equals(newPasswordConfirmation)) {
            throw new UserValidationException.PasswordConfirmationDoesNotMatch();
        }

        return new UserChangePasswordCommand(
                UserId.fromLong(userId),
                PlainPassword.fromString(currentPassword),
                RawPassword.fromString(newPassword)
        );
    }
}
