package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.userchangepassword.UserChangePasswordCommand;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object for password change requests.
 * Validates the security strength of the new password and ensures confirmation matches.
 */
public record UserChangePasswordRequest(
        String currentPassword,
        String newPassword,
        String newPasswordConfirmation
) {
    /**
     * Validates both current and new passwords using domain rules.
     * 
     * @return A map of field names to validation error messages.
     */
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

    /**
     * Transforms the request into a UserChangePasswordCommand.
     * 
     * @param userId The ID of the user performing the change.
     * @return A UserChangePasswordCommand.
     */
    public UserChangePasswordCommand toCommand(Long userId) {
        return new UserChangePasswordCommand(
                UserId.fromLong(userId),
                PlainPassword.fromString(currentPassword),
                RawPassword.fromString(newPassword)
        );
    }
}
