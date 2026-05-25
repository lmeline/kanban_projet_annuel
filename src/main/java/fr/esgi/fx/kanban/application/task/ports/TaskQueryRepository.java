package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

import java.util.List;
import java.util.Optional;

public interface TaskQueryRepository {
    List<TaskSummary> retrieveBoardTasks(BoardId boardId);
    Optional<TaskReadModel> retrieveTask(TaskId taskId);

    final class Failed extends RuntimeException {
        public Failed(Throwable cause) { super("Une erreur est survenue lors de la récupération des données : ", cause); }
    }
}
