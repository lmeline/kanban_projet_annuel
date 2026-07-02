package fr.esgi.fx.kanban.application.task;

import fr.esgi.fx.kanban.application.task.ports.TaskIntegrityChecker;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;

import java.util.HashSet;
import java.util.Set;

public class FakeTaskIntegrityChecker implements TaskIntegrityChecker {

    private final Set<String> validIntegrities = new HashSet<>();

    public void addValidIntegrity(BoardId boardId, ColumnId columnId, TaskTypeId taskTypeId) {
        validIntegrities.add(boardId.value().toString() + columnId.value().toString() + taskTypeId.value().toString());
    }

    @Override
    public boolean hasValidIntegrity(BoardId boardId, ColumnId columnId, TaskTypeId taskTypeId) {
        return validIntegrities.contains(boardId.value().toString() + columnId.value().toString() + taskTypeId.value().toString());
    }
}
