package fr.esgi.fx.kanban.infrastructure.board.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import fr.esgi.fx.kanban.application.board.readmodels.*;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class BoardReadModelRowMapper extends RowMapper {
    public static BoardSummary toSummary(ResultSet rs) throws SQLException {
        return new BoardSummary(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("title"),
                rs.getString("color"),
                rs.getString("last_activity_at"),
                rs.getString("last_modified_at"),
                rs.getLong("tasks_count"),
                toMembersReadModels(rs)
        );
    }

    public static BoardReadModel toReadModel(ResultSet rs) throws SQLException {
        return new BoardReadModel(
                rs.getObject("id", UUID.class).toString(),
                rs.getString("title"),
                rs.getString("color"),
                rs.getString("last_activity_at"),
                rs.getString("last_modified_at"),
                toColumnsReadModels(rs),
                toTaskTypesReadModels(rs),
                toMembersReadModels(rs)
        );
    }

    private static List<BoardMemberReadModel> toMembersReadModels(ResultSet rs) throws SQLException {
        String json = rs.getString("members");
        if (json == null) return List.of();
        try {
            List<BoardMemberReadModel> raw = OBJECT_MAPPER.readValue(
                    json,
                    new TypeReference<List<BoardMemberReadModel>>() {}
            );
            return raw.stream()
                    .map(m -> new BoardMemberReadModel(
                            m.userId(), m.userName(), m.email(), m.role()))
                    .toList();
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize members", e);
        }
    }

    private static List<ColumnReadModel> toColumnsReadModels(ResultSet rs) throws SQLException {
        String json = rs.getString("columns");
        if (json == null) return List.of();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize columns", e);
        }
    }

    private static List<TaskTypeReadModel> toTaskTypesReadModels(ResultSet rs) throws SQLException {
        String json = rs.getString("task_types");
        if (json == null) return List.of();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize task_types", e);
        }
    }
}
