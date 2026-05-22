package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for updating both the label and color of an existing task type within a board.
 *
 * @param authorId   Identity of the user performing the action.
 * @param boardId    Identity of the board owning the task type.
 * @param taskTypeId Identity of the task type to update.
 * @param label      New label.
 * @param color      New color.
 */
public record UpdateTaskTypeInfosCommand(
        UserId authorId,
        BoardId boardId,
        TaskTypeId taskTypeId,
        Label label,
        Color color
) implements Command {}
