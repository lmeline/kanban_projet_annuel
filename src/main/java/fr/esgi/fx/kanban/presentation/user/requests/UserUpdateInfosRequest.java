package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object for profile update requests.
 * Validates new profile data formats before applying changes.
 */
public record UserUpdateInfosRequest(
        String userName,
        String email
) {
    /**
     * Validates the new username and email formats.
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

        return errors;
    }

    /**
     * Transforms the request into a UserUpdateInfosCommand.
     * 
     * @param userId The ID of the user being updated.
     * @return A UserUpdateInfosCommand.
     */
    public UserUpdateInfosCommand toCommand(Long userId) {
        return new UserUpdateInfosCommand(
                UserId.fromLong(userId),
                UserName.fromString(userName),
                Email.fromString(email)
        );
    }
}
