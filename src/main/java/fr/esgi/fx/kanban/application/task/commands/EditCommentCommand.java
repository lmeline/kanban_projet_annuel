package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for editing an existing comment of a task.
 *
 * @param authorId   Identity of the user performing the action (must be the comment's author).
 * @param taskId     Identity of the task holding the comment.
 * @param commentId  Identity of the comment being edited.
 * @param newContent New content to apply.
 */
public record EditCommentCommand(
        UserId authorId,
        TaskId taskId,
        CommentId commentId,
        Content newContent
) implements Command { }
