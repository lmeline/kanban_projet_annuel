package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;

/**
 * Handles {@link RetrieveTaskQuery} by delegating to the read-side repository.
 * Translates a missing task into {@link TaskException.NotFound}.
 */
public class RetrieveTaskQueryHandler implements QueryHandler<RetrieveTaskQuery, TaskReadModel> {
    private final TaskQueryRepository repository;

    public RetrieveTaskQueryHandler(TaskQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public TaskReadModel handle(RetrieveTaskQuery query) {
        return repository.retrieveTask(query.taskId())
                .orElseThrow(() -> new TaskException.NotFound(query.taskId()));
    }
}
