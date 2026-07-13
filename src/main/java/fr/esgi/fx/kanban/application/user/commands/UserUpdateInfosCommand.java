package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

public record UserUpdateInfosCommand(
        UserId id,
        UserName userName,
        Email email
) implements Command {
}
