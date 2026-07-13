package fr.esgi.fx.kanban.application.purchase.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command to start the purchase of a board.
 *
 * @param userId the buyer (future board OWNER).
 * @param title  the board title.
 * @param color  the board color.
 */
public record InitiateBoardPurchaseCommand(UserId userId, BoardTitle title, Color color) implements Command {
}
