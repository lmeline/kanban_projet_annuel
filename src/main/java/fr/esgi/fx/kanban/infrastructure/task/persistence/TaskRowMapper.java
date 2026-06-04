package fr.esgi.fx.kanban.infrastructure.task.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.task.Attachment;
import fr.esgi.fx.kanban.domain.task.Comment;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.FileName;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.Priority;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class TaskRowMapper extends RowMapper {

    public static Task toAggregate(ResultSet rs) throws SQLException {
        UUID assignee = rs.getObject("assignee_id", UUID.class);
        String content = rs.getString("content");

        return Task.restore(
                TaskId.fromUuid(rs.getObject("id", UUID.class)),
                BoardId.fromUuid(rs.getObject("board_id", UUID.class)),
                TaskTitle.fromString(rs.getString("title")),
                content != null ? Content.fromString(content) : null,
                Priority.fromString(rs.getString("priority")),
                TaskTypeId.fromUuid(rs.getObject("task_type_id", UUID.class)),
                ColumnId.fromUuid(rs.getObject("column_id", UUID.class)),
                Position.of(rs.getDouble("position")),
                assignee != null ? UserId.fromUuid(assignee) : null,
                toAttachments(rs),
                toComments(rs)
        );
    }

    private static List<Attachment> toAttachments(ResultSet rs) throws SQLException {
        String json = rs.getString("attachments");
        if (json == null) return List.of();
        try {
            JsonNode array = OBJECT_MAPPER.readTree(json);
            List<Attachment> attachments = new ArrayList<>();
            if (array == null || array.isNull()) return attachments;
            for (JsonNode node : array) {
                attachments.add(Attachment.restore(
                        AttachmentId.fromString(node.get("id").asText()),
                        node.get("file_path").asText(),
                        FileName.fromString(node.get("file_name").asText()),
                        UserId.fromString(node.get("uploaded_by_id").asText())
                ));
            }
            return attachments;
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize attachments", e);
        }
    }

    private static List<Comment> toComments(ResultSet rs) throws SQLException {
        String json = rs.getString("comments");
        if (json == null) return List.of();
        try {
            JsonNode array = OBJECT_MAPPER.readTree(json);
            List<Comment> comments = new ArrayList<>();
            if (array == null || array.isNull()) return comments;
            for (JsonNode node : array) {
                comments.add(Comment.restore(
                        CommentId.fromString(node.get("id").asText()),
                        UserId.fromString(node.get("author_id").asText()),
                        Content.fromString(node.get("content").asText())
                ));
            }
            return comments;
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize comments", e);
        }
    }
}
