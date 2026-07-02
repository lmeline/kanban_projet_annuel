package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for posting a new comment on an existing task.
 *
 * @param authorId Identity of the user posting the comment.
 * @param taskId   Identity of the task being commented on.
 * @param content  Body of the comment.
 */
public record AddCommentCommand(
        UserId authorId,
        TaskId taskId,
        Content content
) implements Command { }
