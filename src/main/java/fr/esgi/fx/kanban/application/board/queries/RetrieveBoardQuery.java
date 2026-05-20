package fr.esgi.fx.kanban.application.board.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

/**
 * Query asking for the full read model of a single board, identified by its id.
 * Available to any authenticated user; per-action authorisation will be enforced
 * by the write-side use cases.
 */
public record RetrieveBoardQuery(
        BoardId boardId
) implements Query { }
