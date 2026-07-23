package fr.esgi.fx.kanban.infrastructure.task.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import fr.esgi.fx.kanban.application.task.readmodels.AssignedTaskSummary;
import fr.esgi.fx.kanban.application.task.readmodels.AttachmentReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.CommentReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskColumnTransitionReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;


import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.sql.ResultSet;

public final class TaskReadModelRowMapper extends RowMapper {
    public static TaskSummary toSummary(ResultSet rs) throws SQLException {
        UUID assignee = rs.getObject("assignee_id", UUID.class);

        return new TaskSummary(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("title"),
                rs.getString("priority"),
                rs.getObject("task_type_id", UUID.class).toString(),
                rs.getObject("column_id", UUID.class).toString(),
                rs.getDouble("position"),
                rs.getInt("comments_count"),
                assignee != null ? assignee.toString() : null,
                rs.getTimestamp("last_activity_at").toLocalDateTime().toString(),
                rs.getObject("board_id", UUID.class).toString()
        );
    }

    public static AssignedTaskSummary toAssignedSummary(ResultSet rs) throws SQLException {
        return new AssignedTaskSummary(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("title"),
                rs.getString("priority"),
                rs.getInt("comments_count"),
                rs.getTimestamp("last_activity_at").toLocalDateTime().toString(),
                rs.getObject("board_id", UUID.class).toString(),
                rs.getString("board_name"),
                rs.getString("task_type_name"),
                rs.getString("task_type_color"),
                rs.getString("column_name"),
                rs.getString("column_color")
        );
    }

    public static TaskReadModel toReadModel(ResultSet rs) throws SQLException {
        UUID assignee = rs.getObject("assignee_id", UUID.class);

        return new TaskReadModel(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("title"),
                rs.getString("priority"),
                rs.getObject("task_type_id", UUID.class).toString(),
                assignee != null ? assignee.toString() : null,
                rs.getObject("column_id", UUID.class).toString(),
                rs.getString("content"),
                toAttachmentReadModels(rs),
                toCommentReadModels(rs),
                toColumnTransitionReadModels(rs),
                rs.getObject("board_id", UUID.class).toString(),
                rs.getTimestamp("last_modified_at").toLocalDateTime().toString()
        );
    }

    private static List<AttachmentReadModel> toAttachmentReadModels(ResultSet rs) throws SQLException {
        String json = rs.getString("attachments");
        if (json == null) return List.of();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize attachments", e);
        }
    }

    private static List<CommentReadModel> toCommentReadModels(ResultSet rs) throws SQLException {
        String json = rs.getString("comments");
        if (json == null) return List.of();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize comments", e);
        }
    }

    private static List<TaskColumnTransitionReadModel> toColumnTransitionReadModels(ResultSet rs) throws SQLException {
        String json = rs.getString("column_transitions");
        if (json == null) return List.of();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize column transitions", e);
        }
    }
}
