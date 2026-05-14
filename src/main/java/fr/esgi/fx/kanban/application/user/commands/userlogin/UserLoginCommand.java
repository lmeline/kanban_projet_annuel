package fr.esgi.fx.kanban.application.user.commands.userlogin;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

public record UserLoginCommand (
        UserName username,
        PlainPassword password
) implements Command { }
