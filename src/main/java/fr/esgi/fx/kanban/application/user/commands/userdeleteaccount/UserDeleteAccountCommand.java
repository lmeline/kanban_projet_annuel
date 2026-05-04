package fr.esgi.fx.kanban.application.user.commands.userdeleteaccount;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record UserDeleteAccountCommand(UserId userId) implements Command {
}
