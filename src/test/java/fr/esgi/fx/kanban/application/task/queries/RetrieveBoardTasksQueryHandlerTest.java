package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.task.FakeTaskQueryRepository;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RetrieveBoardTasksQueryHandlerTest {

    private FakeTaskQueryRepository repository;
    private RetrieveBoardTasksQueryHandler handler;

    @BeforeEach
    void setUp() {
        repository = new FakeTaskQueryRepository();
        handler = new RetrieveBoardTasksQueryHandler(repository);
    }

    @Test
    void it_should_retrieve_board_tasks() {
        BoardId boardId = BoardId.generate();
        TaskId taskId = TaskId.generate();
        TaskReadModel readModel = new TaskReadModel(
                taskId.value().toString(), "Title", "LOW", "typeId", null, "columnId", "content",
                List.of(), List.of(), List.of(), boardId.value().toString(), "2026-06-04"
        );
        repository.addTask(taskId, readModel);

        RetrieveBoardTasksQuery query = new RetrieveBoardTasksQuery(boardId);
        List<TaskSummary> summaries = handler.handle(query);

        assertEquals(1, summaries.size());
        assertEquals(taskId.value().toString(), summaries.get(0).id());
    }

    @Test
    void it_should_return_empty_list_when_no_tasks() {
        RetrieveBoardTasksQuery query = new RetrieveBoardTasksQuery(BoardId.generate());
        List<TaskSummary> summaries = handler.handle(query);

        assertTrue(summaries.isEmpty());
    }
}
