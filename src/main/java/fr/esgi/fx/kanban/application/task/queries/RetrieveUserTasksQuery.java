package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.application.shared.queries.parameters.Pagination;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Query asking for the tasks assigned to a given user.
 * Carries the connected user identity and the pagination parameters.
 */
public record RetrieveUserTasksQuery(
        UserId connectedUser,
        Pagination pagination
) implements Query { }
