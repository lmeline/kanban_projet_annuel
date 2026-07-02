package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for changing (or removing) the assignee of an existing task.
 *
 * @param authorId   Identity of the user performing the action.
 * @param taskId     Identity of the task whose assignment is changing.
 * @param assigneeId New assignee, or {@code null} to remove the current assignment.
 */
public record ChangeAssignmentCommand(
        UserId authorId,
        TaskId taskId,
        UserId assigneeId
) implements Command { }
