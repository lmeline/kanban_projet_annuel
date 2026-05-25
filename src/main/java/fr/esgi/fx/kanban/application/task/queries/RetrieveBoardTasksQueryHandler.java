package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;

import java.util.List;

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
