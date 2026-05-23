package fr.esgi.fx.kanban.infrastructure.board.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import fr.esgi.fx.kanban.application.board.readmodels.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Identifier;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BoardReadModelRowMapper extends RowMapper {
    public static BoardSummary toSummary(ResultSet rs) throws SQLException {
        return new BoardSummary(
                Identifier.fromLong(rs.getLong("id")).toString(),
                rs.getString("title"),
                rs.getString("color"),
                rs.getString("last_activity_at"),
                rs.getLong("tasks_count"),
                toMembersReadModels(rs)
        );
    }

    public static BoardReadModel toReadModel(ResultSet rs) throws SQLException {
        return new BoardReadModel(
                Identifier.fromLong(rs.getLong("id")).toString(),
                rs.getString("title"),
                rs.getString("color"),
                rs.getString("last_activity_at"),
                toColumnsReadModels(rs),
                toTaskTypesReadModels(rs),
                toMembersReadModels(rs)
        );
    }

    private static List<BoardMemberReadModel> toMembersReadModels(ResultSet rs) throws SQLException {
        try {
            List<BoardMemberReadModel> raw = OBJECT_MAPPER.readValue(
                    rs.getString("members"),
                    new TypeReference<List<BoardMemberReadModel>>() {}
            );
            return raw.stream()
                    .map(m -> new BoardMemberReadModel(
                            Identifier.fromString(m.userId()).toString(),
                            m.userName(), m.email(), m.role()))
                    .toList();
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize members", e);
        }
    }

    private static List<ColumnReadModel> toColumnsReadModels(ResultSet rs) throws SQLException {
        try {
            List<ColumnReadModel> raw = OBJECT_MAPPER.readValue(
                    rs.getString("columns"),
                    new TypeReference<List<ColumnReadModel>>() {}
            );
            return raw.stream()
                    .map(c -> new ColumnReadModel(
                            Identifier.fromString(c.id()).toString(),
                            c.label(), c.color(), c.position()))
                    .toList();
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize columns", e);
        }
    }

    private static List<TaskTypeReadModel> toTaskTypesReadModels(ResultSet rs) throws SQLException {
        try {
            List<TaskTypeReadModel> raw = OBJECT_MAPPER.readValue(
                    rs.getString("task_types"),
                    new TypeReference<List<TaskTypeReadModel>>() {}
            );
            return raw.stream()
                    .map(tt -> new TaskTypeReadModel(
                            Identifier.fromString(tt.id()).toString(),
                            tt.label(), tt.color()))
                    .toList();
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize task_types", e);
        }
    }
}
