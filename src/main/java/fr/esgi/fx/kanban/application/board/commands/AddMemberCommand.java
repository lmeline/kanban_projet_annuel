package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for adding a new member to a board.
 *
 * @param authorId Identity of the user performing the action.
 * @param boardId  Identity of the target board.
 * @param memberId Identity of the user to add as member.
 */
public record AddMemberCommand(
        UserId authorId,
        BoardId boardId,
        UserId memberId
) implements Command { }
