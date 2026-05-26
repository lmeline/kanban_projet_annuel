package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.List;

/**
 * Command for reordering all columns of a board in a single atomic operation.
 * The {@code orderedColumnIds} list must contain exactly the current column
 * identities of the board, in their desired final order — partial reorders
 * are refused by the aggregate.
 *
 * @param authorId         Identity of the user performing the action.
 * @param boardId          Identity of the target board.
 * @param orderedColumnIds Column identities in their desired final order.
 */
public record RearrangeColumnsCommand(
        UserId authorId,
        BoardId boardId,
        List<ColumnId> orderedColumnIds
) implements Command {}
