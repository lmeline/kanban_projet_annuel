package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for changing the priority of an existing task.
 *
 * @param authorId    Identity of the user performing the action.
 * @param taskId      Identity of the task whose priority is being changed.
 * @param newPriority New priority to apply.
 */
public record ChangePriorityCommand(
        UserId authorId,
        TaskId taskId,
        Priority newPriority
) implements Command { }
