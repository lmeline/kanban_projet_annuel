package fr.esgi.fx.kanban.infrastructure.task.persistence;

import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;


import java.sql.SQLException;
import java.util.UUID;
import java.sql.ResultSet;

public class TaskReadModelRowMapper extends RowMapper {
    public static TaskSummary toSummary(ResultSet rs) throws SQLException {
        UUID assignee = rs.getObject("assignee_id", UUID.class);

        return new TaskSummary(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("title"),
                rs.getString("priority"),
                rs.getObject("task_type_id", UUID.class).toString(),
                rs.getObject("column_id", UUID.class).toString(),
                rs.getInt("comments_count"),
                assignee != null ? assignee.toString() : null,
                rs.getTimestamp("last_modified_at").toLocalDateTime().toString(),
                rs.getTimestamp("last_activity_at").toLocalDateTime().toString()
        );
    }
}
