package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for creating a new board with a generic default structure.
 *
 * @param boardId the board identity, supplied by the caller.
 * @param owner   identity of the user creating the board (becomes OWNER).
 * @param title   the board title.
 * @param color   the board color.
 */
public record CreateBoardCommand(BoardId boardId, UserId owner, BoardTitle title, Color color) implements Command {
}
