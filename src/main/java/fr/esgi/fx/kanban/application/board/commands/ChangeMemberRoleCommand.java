package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record ChangeMemberRoleCommand(
        UserId authorId,
        BoardId boardId,
        UserId memberId,
        BoardRole newRole
) implements Command {}
