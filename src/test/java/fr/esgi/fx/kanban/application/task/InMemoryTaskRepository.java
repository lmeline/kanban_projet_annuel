package fr.esgi.fx.kanban.application.task;

import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryTaskRepository implements TaskRepository {

    private final Map<TaskId, Task> tasks = new HashMap<>();

    @Override
    public Optional<Task> findById(TaskId taskId) throws TaskException.RepositoryFailure {
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public void create(Task task) throws TaskException.RepositoryFailure {
        if (tasks.containsKey(task.id())) {
            throw new TaskException.RepositoryFailure(new IllegalStateException("Task already exists"));
        }
        tasks.put(task.id(), task);
    }

    @Override
    public void save(Task task) throws TaskException.RepositoryFailure {
        tasks.put(task.id(), task);
    }

    @Override
    public void delete(TaskId taskId) throws TaskException.RepositoryFailure {
        tasks.remove(taskId);
    }

    @Override
    public Position positionBetween(ColumnId columnId, TaskId before, TaskId after) throws TaskException.RepositoryFailure {
        List<Task> columnTasks = tasks.values().stream()
                .filter(t -> t.columnId().equals(columnId))
                .sorted(Comparator.comparing(t -> t.position().value()))
                .collect(Collectors.toList());

        Position beforePos = before == null ? null : tasks.get(before).position();
        Position afterPos = after == null ? null : tasks.get(after).position();

        return Position.between(beforePos, afterPos);
    }
}
