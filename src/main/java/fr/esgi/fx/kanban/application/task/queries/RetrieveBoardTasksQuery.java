package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

/**
 * Query asking for the light summaries of every task contained in a given board.
 * Available to any authenticated user; per-action authorisation is enforced by
 * the write-side use cases.
 */
public record RetrieveBoardTasksQuery(
        BoardId boardId
) implements Query {}
