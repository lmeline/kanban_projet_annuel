package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for moving a task to a (possibly new) column at a precise position.
 *
 * <p>The actual position is computed server-side via
 * {@link fr.esgi.fx.kanban.domain.task.ports.TaskRepository#positionBetween} between
 * the two neighbour ids provided by the front (drag-and-drop intent). Either neighbour
 * may be {@code null} to mean "no neighbour on that side" (drop at the top, at the
 * bottom, or in an empty filtered view).</p>
 *
 * @param authorId       Identity of the user performing the move.
 * @param taskId         Identity of the task being moved.
 * @param targetColumnId Destination column.
 * @param beforeTaskId   Id of the task above the drop, or {@code null}.
 * @param afterTaskId    Id of the task below the drop, or {@code null}.
 */
public record MoveTaskCommand(
        UserId authorId,
        TaskId taskId,
        ColumnId targetColumnId,
        TaskId beforeTaskId,
        TaskId afterTaskId
) implements Command { }
