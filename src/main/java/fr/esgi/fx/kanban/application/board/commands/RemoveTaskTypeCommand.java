package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record RemoveTaskTypeCommand(
        UserId authorId,
        BoardId boardId,
        TaskTypeId taskTypeToDeleteId
) implements Command { }
