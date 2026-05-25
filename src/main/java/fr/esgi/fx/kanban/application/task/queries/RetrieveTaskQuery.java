package fr.esgi.fx.kanban.application.task.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

public record RetrieveTaskQuery(
        TaskId taskId
) implements Query {}
