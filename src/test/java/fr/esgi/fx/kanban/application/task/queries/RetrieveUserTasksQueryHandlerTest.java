package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.parameters.Pagination;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.application.task.FakeTaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.AssignedTaskSummary;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RetrieveUserTasksQueryHandler Unit Tests")
class RetrieveUserTasksQueryHandlerTest {

    private FakeTaskQueryRepository repository;
    private RetrieveUserTasksQueryHandler handler;

    @BeforeEach
    void setUp() {
        repository = new FakeTaskQueryRepository();
        handler = new RetrieveUserTasksQueryHandler(repository);
    }

    @Test
    @DisplayName("Should retrieve tasks assigned to a specific user")
    void shouldRetrieveUserTasks() {
        UserId userId = UserId.generate();
        TaskId taskId1 = TaskId.generate();
        TaskId taskId2 = TaskId.generate();

        TaskReadModel task1 = new TaskReadModel(
                taskId1.toString(),
                "Task 1",
                "MEDIUM",
                "type-1",
                userId.toString(),
                "column-1",
                "Content 1",
                List.of(),
                List.of(),
                List.of(),
                "board-1",
                "2026-07-12T10:00:00"
        );

        TaskReadModel task2 = new TaskReadModel(
                taskId2.toString(),
                "Task 2",
                "HIGH",
                "type-1",
                userId.toString(),
                "column-2",
                "Content 2",
                List.of(),
                List.of(),
                List.of(),
                "board-1",
                "2026-07-12T10:05:00"
        );

        TaskReadModel task3 = new TaskReadModel(
                TaskId.generate().toString(),
                "Task 3",
                "LOW",
                "type-1",
                UserId.generate().toString(), 
                "column-1",
                "Content 3",
                List.of(),
                List.of(),
                List.of(),
                "board-1",
                "2026-07-12T10:10:00"
        );

        repository.addTask(taskId1, task1);
        repository.addTask(taskId2, task2);
        repository.addTask(TaskId.fromString(task3.taskId()), task3);

        RetrieveUserTasksQuery query = new RetrieveUserTasksQuery(userId, Pagination.defaultPagination());
        Paginator<AssignedTaskSummary> result = handler.handle(query);

        assertNotNull(result);
        assertEquals(2, result.items().size());
        assertTrue(result.items().stream().map(AssignedTaskSummary::id).toList()
                .containsAll(List.of(taskId1.toString(), taskId2.toString())));
    }

    @Test
    @DisplayName("Should return empty list if no tasks are assigned to the user")
    void shouldReturnEmptyIfNoTasks() {
        UserId userId = UserId.generate();
        RetrieveUserTasksQuery query = new RetrieveUserTasksQuery(userId, Pagination.defaultPagination());
        Paginator<AssignedTaskSummary> result = handler.handle(query);

        assertNotNull(result);
        assertTrue(result.items().isEmpty());
        assertFalse(result.hasNext());
    }
}
