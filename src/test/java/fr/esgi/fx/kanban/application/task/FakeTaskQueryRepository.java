package fr.esgi.fx.kanban.application.task;

import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.application.task.ports.TaskQueryRepository;
import fr.esgi.fx.kanban.application.task.queries.RetrieveUserTasksQuery;
import fr.esgi.fx.kanban.application.task.readmodels.AssignedTaskSummary;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

import java.util.*;

public class FakeTaskQueryRepository implements TaskQueryRepository {

    private final Map<TaskId, TaskReadModel> tasks = new HashMap<>();

    @Override
    public Paginator<AssignedTaskSummary> retrieveUserTasks(RetrieveUserTasksQuery query) {
        List<AssignedTaskSummary> summaries = tasks.values().stream()
                .filter(t -> t.assigneeId() != null && t.assigneeId().equals(query.connectedUser().value().toString()))
                .map(t -> new AssignedTaskSummary(
                        t.taskId(),
                        t.title(),
                        t.priority(),
                        t.comments().size(),
                        t.lastModifiedAt(),
                        t.boardId(),
                        "Board " + t.boardId(),
                        "Type " + t.taskTypeId(),
                        "#000000",
                        "Column " + t.columnId(),
                        "#ffffff"
                ))
                .sorted(Comparator.comparing(AssignedTaskSummary::lastActivityAt).reversed())
                .skip((long) (query.pagination().page() - 1) * query.pagination().size())
                .limit(query.pagination().size() + 1)
                .toList();

        boolean hasNext = summaries.size() > query.pagination().size();
        List<AssignedTaskSummary> result = hasNext ? new ArrayList<>(summaries.subList(0, query.pagination().size())) : summaries;

        return new Paginator<>(result, hasNext);
    }

    @Override
    public List<TaskSummary> retrieveBoardTasks(BoardId boardId) {
        return tasks.values().stream()
                .filter(t -> t.boardId().equals(boardId.value().toString()))
                .map(t -> new TaskSummary(
                        t.taskId(),
                        t.title(),
                        t.priority(),
                        t.taskTypeId(),
                        t.columnId(),
                        0.0, 
                        t.comments().size(),
                        t.assigneeId(),
                        t.lastModifiedAt(),
                        t.boardId()
                ))
                .toList();
    }

    @Override
    public Optional<TaskReadModel> retrieveTask(TaskId taskId) {
        return Optional.ofNullable(tasks.get(taskId));
    }

    public void addTask(TaskId taskId, TaskReadModel readModel) {
        tasks.put(taskId, readModel);
    }
}
