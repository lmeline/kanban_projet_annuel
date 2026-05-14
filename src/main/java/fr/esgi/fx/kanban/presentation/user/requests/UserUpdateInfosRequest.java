package fr.esgi.fx.kanban.presentation.user.requests;

import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public record UserUpdateInfosRequest(
        @NotNull
        @NotBlank
        String userName,
        @NotNull
        @NotBlank
        String email

) {
    public UserUpdateInfosCommand toCommand(Long userId) {
        return new UserUpdateInfosCommand(
                UserId.fromLong(userId),
                UserName.fromString(userName),
                Email.fromString(email)
        );
    }
}
