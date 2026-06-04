package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for renaming an existing task.
 *
 * @param authorId Identity of the user performing the action.
 * @param taskId   Identity of the task to rename.
 * @param newTitle New title to apply.
 */
public record RenameTaskCommand(
        UserId authorId,
        TaskId taskId,
        TaskTitle newTitle
) implements Command { }
