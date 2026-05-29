package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for removing an existing column from a board.
 *
 * @param authorId         Identity of the user performing the action.
 * @param boardId          Identity of the target board.
 * @param columnToDeleteId Identity of the column to remove.
 */
public record RemoveColumnCommand(
        UserId authorId,
        BoardId boardId,
        ColumnId columnToDeleteId
) implements Command {
}
