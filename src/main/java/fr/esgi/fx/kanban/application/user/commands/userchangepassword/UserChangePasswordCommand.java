package fr.esgi.fx.kanban.application.user.commands.userchangepassword;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record UserChangePasswordCommand(
        UserId userId,
        PlainPassword currentPassword,
        RawPassword newPassword
) implements Command {}
