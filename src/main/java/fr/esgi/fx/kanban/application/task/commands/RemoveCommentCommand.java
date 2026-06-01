package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for removing an existing comment from a task.
 *
 * @param authorId  Identity of the user performing the action (must be the comment's author).
 * @param taskId    Identity of the task holding the comment.
 * @param commentId Identity of the comment to remove.
 */
public record RemoveCommentCommand(
        UserId authorId,
        TaskId taskId,
        CommentId commentId
) implements Command { }
