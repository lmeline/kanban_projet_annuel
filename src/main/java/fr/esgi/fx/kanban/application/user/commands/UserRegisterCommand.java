package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

public record UserRegisterCommand(
    UserName userName,
    Email email,
    RawPassword password
) implements Command { }
