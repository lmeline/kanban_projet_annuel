package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.task.FakeTaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RetrieveTaskQueryHandlerTest {

    private FakeTaskQueryRepository repository;
    private RetrieveTaskQueryHandler handler;

    @BeforeEach
    void setUp() {
        repository = new FakeTaskQueryRepository();
        handler = new RetrieveTaskQueryHandler(repository);
    }

    @Test
    void it_should_retrieve_task() {
        TaskId taskId = TaskId.generate();
        TaskReadModel readModel = new TaskReadModel(
                taskId.value().toString(), "Title", "LOW", "typeId", null, "columnId", "content",
                List.of(), List.of(), List.of(), "boardId", "2026-06-04"
        );
        repository.addTask(taskId, readModel);

        RetrieveTaskQuery query = new RetrieveTaskQuery(taskId);
        TaskReadModel result = handler.handle(query);

        assertEquals(readModel, result);
    }

    @Test
    void it_should_throw_not_found_when_task_missing() {
        TaskId taskId = TaskId.generate();
        RetrieveTaskQuery query = new RetrieveTaskQuery(taskId);

        assertThrows(TaskException.NotFound.class, () -> handler.handle(query));
    }
}
