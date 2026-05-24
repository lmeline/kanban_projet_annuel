package fr.esgi.fx.kanban.infrastructure.board.persistence;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class H2BoardRepository extends H2Repository implements BoardRepository {
    public H2BoardRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public void save(Board board) {
        try {
            database.transaction(conn -> {
                database.update(
                        conn,
                        "UPDATE boards SET title = ?, color = ?, last_modified_at = ?, last_activity_at = ? WHERE id = ?",
                        board.title().value(),
                        board.color().value(),
                        board.timeStamps().lastModifiedAt(),
                        board.timeStamps().lastActivityAt(),
                        board.id().value()
                );

                database.batch(
                        conn,
                        "UPDATE columns SET label = ?, color = ?, position = ? WHERE id = ?",
                        board.columns(),
                        (stmt, c) -> {
                            stmt.setString(1, c.label().value());
                            stmt.setString(2, c.color().value());
                            stmt.setInt(3, c.position().value());
                            stmt.setObject(4, c.id().value());
                        }
                );

                syncTaskTypes(conn, board.id(), board.taskTypes());
                syncMembers(conn, board.id(), board.members());

            });
        } catch (DatabaseException e) {
            throw new BoardException.RepositoryFailure(e);
        }
    }

    private void syncTaskTypes(Connection conn, BoardId boardId, List<TaskType> taskTypes) throws SQLException {
        String quotedIds = taskTypes.stream()
                .map(tt -> "'" + tt.id().value() + "'")
                .collect(Collectors.joining(","));

        String deleteSql = quotedIds.isEmpty()
                ? "DELETE FROM task_types WHERE board_id = ?"
                : "DELETE FROM task_types WHERE board_id = ? AND id NOT IN (" + quotedIds + ")";

        database.update(conn, deleteSql, boardId.value());

        database.batch(
                conn,
                "MERGE INTO task_types (id, label, color, board_id) KEY(id) VALUES (?, ?, ?, ?)",
                taskTypes,
                (stmt, tt) -> {
                    stmt.setObject(1, tt.id().value());
                    stmt.setString(2, tt.label().value());
                    stmt.setString(3, tt.color().value());
                    stmt.setObject(4, boardId.value());
                }
        );
    }

    private void syncMembers(Connection conn, BoardId boardId, List<BoardMember> boardMembers) throws SQLException {
        String quotedIds = boardMembers.stream()
                .map(tt -> "'" + tt.id().value() + "'")
                .collect(Collectors.joining(","));

        if (!quotedIds.isEmpty()) {
            database.update(
                    conn,
                    "DELETE FROM boards_members WHERE board_id = ? AND user_id NOT IN (" + quotedIds + ")",
                    boardId.value());
        }

        database.batch(
                conn,
                "MERGE INTO boards_members (user_id, board_id, board_role) KEY(user_id, board_id) VALUES (?, ?, ?)",
                boardMembers,
                (stmt, bm) -> {
                    stmt.setObject(1, bm.id().value());
                    stmt.setObject(2, boardId.value());
                    stmt.setString(3, bm.role().toString());
                }
        );

    }

    @Override
    public Optional<Board> findById(BoardId boardId) {
        try {
            return database.queryOne(
                    "SELECT * FROM v_board_aggregate WHERE id = ?",
                    BoardRowMapper::toAggregate,
                    boardId.value()
            );
        } catch (DatabaseException e) {
            throw new BoardException.RepositoryFailure(e);
        }
    }
}
