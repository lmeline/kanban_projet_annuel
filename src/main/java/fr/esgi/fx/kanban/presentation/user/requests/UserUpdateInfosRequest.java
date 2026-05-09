package fr.esgi.fx.kanban.presentation.user.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommand;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public record UserUpdateInfosRequest(
        Long userId,
        String userName,
        String password,
        @Email
        String email

) {
    public UserUpdateInfosCommand toCommand() {
        return new UserUpdateInfosCommand(
                new UserId(userId),
                Optional.ofNullable(userName).map(UserName::new),
                Optional.ofNullable(password).map(RawPassword::new),
                Optional.ofNullable(password).map(RawPassword::new),
                Optional.ofNullable(email).map(fr.esgi.fx.kanban.domain.user.valueobjects.Email::new)
        );
    }
}
