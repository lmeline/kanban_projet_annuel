package fr.esgi.fx.kanban.infrastructure.board.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.f4b6a3.tsid.Tsid;
import fr.esgi.fx.kanban.application.board.readmodels.*;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BoardReadModelRowMapper extends RowMapper {
    public static BoardSummary toSummary(ResultSet rs) throws SQLException {
        return new BoardSummary(
                toBase32(rs.getLong("id")),
                rs.getString("title"),
                rs.getString("color"),
                rs.getString("last_activity_at"),
                rs.getLong("tasks_count"),
                toMembersReadModels(rs)
        );
    }

    public static BoardReadModel toReadModel(ResultSet rs) throws SQLException {
        return new BoardReadModel(
                toBase32(rs.getLong("id")),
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
                    .map(m -> new BoardMemberReadModel(toBase32(m.userId()), m.userName(), m.email(), m.role()))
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
                    .map(c -> new ColumnReadModel(toBase32(c.id()), c.label(), c.color(), c.position()))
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
                    .map(tt -> new TaskTypeReadModel(toBase32(tt.id()), tt.label(), tt.color()))
                    .toList();
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize task_types", e);
        }
    }

    /**
     * Converts either a raw Long or a decimal-as-String id (as produced by Jackson
     * when reading numeric JSON fields into String) into the canonical base32 form.
     */
    private static String toBase32(long value) {
        return Tsid.from(value).toString();
    }

    private static String toBase32(String decimalOrBase32) {
        if (decimalOrBase32 == null) return null;
        try {
            return Tsid.from(Long.parseLong(decimalOrBase32)).toString();
        } catch (NumberFormatException e) {
            // Already base32, return as-is
            return decimalOrBase32;
        }
    }
}
