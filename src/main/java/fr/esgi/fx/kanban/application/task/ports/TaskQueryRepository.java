package fr.esgi.fx.kanban.application.task.ports;

import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

import java.util.List;

public interface TaskQueryRepository {
    List<TaskSummary> retrieveBoardTasks(BoardId boardId);

    final class Failed extends RuntimeException {
        public Failed(Throwable cause) { super("Une erreur est survenue lors de la récupération des données : ", cause); }
    }
}
