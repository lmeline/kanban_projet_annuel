package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for creating a new task inside a column of a board.
 *
 * @param authorId    Identity of the user performing the action.
 * @param boardId     Identity of the target board.
 * @param title       Title of the new task.
 * @param columnId    Column the task initially belongs to.
 * @param taskTypeId  Task type the task is classified under.
 * @param priority    Priority level of the new task.
 * @param assigneeId  Optional assignee — {@code null} if the task starts unassigned.
 */
public record CreateTaskCommand(
        UserId authorId,
        BoardId boardId,
        TaskTitle title,
        ColumnId columnId,
        TaskTypeId taskTypeId,
        Priority priority,
        UserId assigneeId
) implements Command { }
