package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.application.shared.queries.parameters.Pagination;
import fr.esgi.fx.kanban.application.task.queries.RetrieveUserTasksQuery;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record RetrieveUserTasksRequest(
        Integer page,
        Integer size
) {
    public RetrieveUserTasksQuery toQuery(String userId) {
        return new RetrieveUserTasksQuery(
                UserId.fromString(userId),
                Pagination.create(page, size)
        );
    }
}
