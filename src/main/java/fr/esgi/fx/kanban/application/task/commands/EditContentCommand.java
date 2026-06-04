package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for editing the description of an existing task.
 *
 * @param authorId   Identity of the user performing the action.
 * @param taskId     Identity of the task whose content is being edited.
 * @param newContent New content to apply, or {@code null} to clear the existing description.
 */
public record EditContentCommand(
        UserId authorId,
        TaskId taskId,
        Content newContent
) implements Command { }
