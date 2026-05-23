package fr.esgi.fx.kanban.infrastructure.board.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Position;
import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BoardRowMapper extends RowMapper {
    public static Board toAggregate(ResultSet rs) throws SQLException {
        return Board.restore(
                BoardId.fromUuid(rs.getObject("id", UUID.class)),
                BoardTitle.fromString(rs.getString("title")),
                Color.fromString(rs.getString("color")),
                toMembers(rs),
                toColumns(rs),
                toTaskTypes(rs),
                new TimeStamps(
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("last_modified_at").toLocalDateTime(),
                        rs.getTimestamp("last_activity_at").toLocalDateTime()
                )
        );
    }

    private static List<BoardMember> toMembers(ResultSet rs) throws SQLException {
        try {
            JsonNode array = OBJECT_MAPPER.readTree(rs.getString("members"));
            List<BoardMember> members = new ArrayList<>();
            if (array == null || array.isNull()) return members;
            for (JsonNode node : array) {
                members.add(BoardMember.of(
                        UserId.fromString(node.get("user_id").asText()),
                        BoardRole.fromString(node.get("role").asText())
                ));
            }
            return members;
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize members", e);
        }
    }

    private static List<Column> toColumns(ResultSet rs) throws SQLException {
        try {
            JsonNode array = OBJECT_MAPPER.readTree(rs.getString("columns"));
            List<Column> columns = new ArrayList<>();
            if (array == null || array.isNull()) return columns;
            for (JsonNode node : array) {
                columns.add(Column.restore(
                        ColumnId.fromString(node.get("id").asText()),
                        Label.fromString(node.get("label").asText()),
                        Color.fromString(node.get("color").asText()),
                        Position.fromInt(node.get("position").asInt())
                ));
            }
            return columns;
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize columns", e);
        }
    }

    private static List<TaskType> toTaskTypes(ResultSet rs) throws SQLException {
        try {
            JsonNode array = OBJECT_MAPPER.readTree(rs.getString("task_types"));
            List<TaskType> taskTypes = new ArrayList<>();
            if (array == null || array.isNull()) return taskTypes;
            for (JsonNode node : array) {
                taskTypes.add(TaskType.restore(
                        TaskTypeId.fromString(node.get("id").asText()),
                        Label.fromString(node.get("label").asText()),
                        Color.fromString(node.get("color").asText())
                ));
            }
            return taskTypes;
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to deserialize task_types", e);
        }
    }
}
