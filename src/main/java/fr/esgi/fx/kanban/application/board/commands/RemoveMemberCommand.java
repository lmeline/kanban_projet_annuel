package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for removing a member from a board.
 * Covers both the « leave » case (the author removes themselves) and the « kick »
 * case (the author removes someone else); the distinction is enforced by the handler.
 *
 * @param authorId Identity of the user performing the action.
 * @param boardId  Identity of the target board.
 * @param memberId Identity of the user to remove from the board.
 */
public record RemoveMemberCommand(
        UserId authorId,
        BoardId boardId,
        UserId memberId
) implements Command {}
