package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for removing an existing task type from a board.
 *
 * @param authorId           Identity of the user performing the action.
 * @param boardId            Identity of the board owning the task type.
 * @param taskTypeToDeleteId Identity of the task type to remove.
 */
public record RemoveTaskTypeCommand(
        UserId authorId,
        BoardId boardId,
        TaskTypeId taskTypeToDeleteId
) implements Command {}
