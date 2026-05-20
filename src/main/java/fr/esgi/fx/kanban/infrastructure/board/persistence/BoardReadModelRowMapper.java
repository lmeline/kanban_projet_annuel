package fr.esgi.fx.kanban.infrastructure.board.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import fr.esgi.fx.kanban.application.board.readmodels.*;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BoardReadModelRowMapper extends RowMapper {
    public static BoardSummary toSummary(ResultSet rs) throws SQLException {
        return new BoardSummary(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("color"),
                rs.getString("last_activity_at"),
                rs.getLong("tasks_count"),
                toMembersReadModels(rs)
        );
    }

    private static List<BoardMemberReadModel> toMembersReadModels(ResultSet rs) throws SQLException {
        try {
            return OBJECT_MAPPER.readValue(
                    rs.getString("members"),
                    new TypeReference<List<BoardMemberReadModel>>() {}
            );
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize members", e);
        }
    }
}
