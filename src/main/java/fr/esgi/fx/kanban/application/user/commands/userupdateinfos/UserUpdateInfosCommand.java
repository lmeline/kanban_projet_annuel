package fr.esgi.fx.kanban.application.user.commands.userupdateinfos;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.util.Optional;

public record UserUpdateInfosCommand(
        UserId id,
        Optional<UserName> userName,
        Optional<RawPassword> currentPassword,
        Optional<RawPassword> password,
        Optional<Email> email
) implements Command {
}
