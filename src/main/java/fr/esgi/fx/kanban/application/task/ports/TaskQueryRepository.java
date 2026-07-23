package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.application.task.queries.RetrieveUserTasksQuery;
import fr.esgi.fx.kanban.application.task.readmodels.AssignedTaskSummary;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

import java.util.List;
import java.util.Optional;

/**
 * Port for the read side of the Task context.
 * Returns projections optimised for display, never aggregates.
 * Implementations live in the infrastructure layer.
 */
public interface TaskQueryRepository {

    /**
     * Retrieves the paginated list of tasks assigned to the connected user.
     *
     * @param query the query carrying the connected user id and pagination parameters.
     * @return a paginator of assigned task summaries, enriched with board and type names.
     */
    Paginator<AssignedTaskSummary> retrieveUserTasks(RetrieveUserTasksQuery query);

    /**
     * Retrieves the light summaries of all tasks belonging to a board.
     * Returns an empty list if the board has no task (or does not exist).
     *
     * @param boardId the board identity.
     * @return the list of task summaries scoped to this board.
     */
    List<TaskSummary> retrieveBoardTasks(BoardId boardId);

    /**
     * Retrieves the full read model of a single task by its identity.
     *
     * @param taskId the task identity.
     * @return the task read model if found, empty otherwise.
     */
    Optional<TaskReadModel> retrieveTask(TaskId taskId);
}
