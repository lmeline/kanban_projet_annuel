package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for changing the task type of an existing task.
 *
 * @param authorId      Identity of the user performing the action.
 * @param taskId        Identity of the task whose type is being changed.
 * @param newTaskTypeId New task type to apply (must belong to the task's board).
 */
public record ChangeTaskTypeCommand(
        UserId authorId,
        TaskId taskId,
        TaskTypeId newTaskTypeId
) implements Command { }
