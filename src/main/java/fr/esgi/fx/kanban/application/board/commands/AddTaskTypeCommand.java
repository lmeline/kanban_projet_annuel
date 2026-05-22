package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command for adding a new task type to a board.
 *
 * @param authorId Identity of the user performing the action.
 * @param boardId  Identity of the target board.
 * @param label    Label of the task type to create.
 * @param color    Color of the task type to create.
 */
public record AddTaskTypeCommand(
        UserId authorId,
        BoardId boardId,
        Label label,
        Color color
) implements Command {}
