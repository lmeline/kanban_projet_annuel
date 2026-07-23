package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.AssignedTaskSummary;
import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;

/**
 * Handles {@link RetrieveUserTasksQuery} by delegating to the read-side repository.
 * No additional logic: the query path is a thin pass-through to the projection store.
 */
public final class RetrieveUserTasksQueryHandler implements QueryHandler<RetrieveUserTasksQuery, Paginator<AssignedTaskSummary>> {

    private final TaskQueryRepository repository;

    public RetrieveUserTasksQueryHandler(TaskQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public Paginator<AssignedTaskSummary> handle(RetrieveUserTasksQuery query) {
        return repository.retrieveUserTasks(query);
    }
}
