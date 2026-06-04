package fr.esgi.fx.kanban.application.task;

import fr.esgi.fx.kanban.application.task.ports.TaskMovementRecorder;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.ArrayList;
import java.util.List;

public class FakeTaskMovementRecorder implements TaskMovementRecorder {

    public record Record(TaskId taskId, ColumnId fromColumnId, ColumnId toColumnId, UserId actorId) {}

    private final List<Record> records = new ArrayList<>();

    @Override
    public void record(TaskId taskId, ColumnId fromColumnId, ColumnId toColumnId, UserId actorId) {
        records.add(new Record(taskId, fromColumnId, toColumnId, actorId));
    }

    public List<Record> records() {
        return List.copyOf(records);
    }
}
