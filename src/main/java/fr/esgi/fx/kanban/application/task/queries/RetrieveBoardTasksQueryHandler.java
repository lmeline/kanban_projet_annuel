package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;

import java.util.List;

/**
 * Handles {@link RetrieveBoardTasksQuery} by delegating to the read-side repository.
 * No additional logic: the query path is a thin pass-through to the projection store.
 * An empty list is returned when the board has no task (or does not exist).
 */
public final class RetrieveBoardTasksQueryHandler implements QueryHandler<RetrieveBoardTasksQuery, List<TaskSummary>> {
    private final TaskQueryRepository repository;

    public RetrieveBoardTasksQueryHandler(TaskQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<TaskSummary> handle(RetrieveBoardTasksQuery query) {
        return repository.retrieveBoardTasks(query.boardId());
    }
}
