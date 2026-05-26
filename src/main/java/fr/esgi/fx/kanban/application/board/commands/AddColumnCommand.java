package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for adding a new column to a board.
 *
 * @param authorId Identity of the user performing the action.
 * @param boardId  Identity of the target board.
 * @param label    Label of the column to create.
 * @param color    Color of the column to create.
 */
public record AddColumnCommand(
        UserId authorId,
        BoardId boardId,
        Label label,
        Color color
) implements Command {
}
