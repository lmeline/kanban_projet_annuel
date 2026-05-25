package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

public record RetrieveBoardTasksQuery(
        BoardId boardId
) implements Query {}
