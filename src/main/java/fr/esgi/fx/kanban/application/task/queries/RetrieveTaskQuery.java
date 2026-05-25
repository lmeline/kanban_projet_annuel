package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

/**
 * Query asking for the full read model of a single task, identified by its id.
 * Available to any authenticated user; per-action authorisation is enforced by
 * the write-side use cases.
 */
public record RetrieveTaskQuery(
        TaskId taskId
) implements Query {}
