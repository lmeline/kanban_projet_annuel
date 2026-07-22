package fr.esgi.fx.kanban.infrastructure.board.persistence;

import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.ports.TaskIntegrityChecker;
import fr.esgi.fx.kanban.application.user.ports.BoardOwnershipChecker;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class H2BoardRepository extends H2Repository
        implements BoardRepository, BoardMembershipChecker, TaskIntegrityChecker, BoardOwnershipChecker {
    public H2BoardRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public void create(Board board) {
        try {
            database.transaction(conn -> {
                database.update(
                        conn,
                        "INSERT INTO boards (id, title, color) VALUES (?, ?, ?)",
                        board.id().value(),
                        board.title().value(),
                        board.color().value()
                );

                syncTaskTypes(conn, board.id(), board.taskTypes());
                syncMembers(conn, board.id(), board.members());
                syncColumns(conn, board.id(), board.columns());
            });
        } catch (DatabaseException e) {
            throw new BoardException.RepositoryFailure(e);
        }
    }

    @Override
    public void save(Board board) {
        try {
            database.transaction(conn -> {
                database.update(
                        conn,
                        "UPDATE boards SET title = ?, color = ? WHERE id = ?",
                        board.title().value(),
                        board.color().value(),
                        board.id().value()
                );

                syncTaskTypes(conn, board.id(), board.taskTypes());
                syncMembers(conn, board.id(), board.members());
                syncColumns(conn, board.id(), board.columns());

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

    private void syncColumns(Connection conn, BoardId boardId, List<Column> boardColumns) throws SQLException {
        String quotedIds = boardColumns.stream()
                .map(c -> "'" + c.id().value() + "'")
                .collect(Collectors.joining(","));

        if (!quotedIds.isEmpty()) {
            database.update(
                    conn,
                    "DELETE FROM columns WHERE board_id = ? AND id NOT IN (" + quotedIds + ")",
                    boardId.value());
        }

        database.batch(
                conn,
                "MERGE INTO columns (id, board_id, label, color, position) KEY(id) VALUES (?, ?, ?, ?, ?)",
                boardColumns,
                (stmt, c) -> {
                    stmt.setObject(1, c.id().value());
                    stmt.setObject(2, boardId.value());
                    stmt.setString(3, c.label().value());
                    stmt.setString(4, c.color().value());
                    stmt.setInt(5, boardColumns.indexOf(c) + 1);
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

    @Override
    public boolean isMember(UserId userId, BoardId boardId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM boards_members WHERE user_id = ? AND board_id = ?) AS present",
                    rs -> rs.getBoolean("present"),
                    userId.value(), boardId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new BoardMembershipChecker.Failure(e);
        }
    }

    @Override
    public boolean ownsAnyBoard(UserId userId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM boards_members WHERE user_id = ? AND board_role = 'OWNER') AS present",
                    rs -> rs.getBoolean("present"),
                    userId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new BoardOwnershipChecker.Failure(e);
        }
    }

    @Override
    public boolean hasValidIntegrity(BoardId boardId, ColumnId columnId, TaskTypeId taskTypeId) {
        try {
            return database.queryOne(
                    """
                            SELECT (
                                EXISTS(SELECT 1 FROM `columns`   WHERE id = ? AND board_id = ?)
                            AND EXISTS(SELECT 1 FROM task_types WHERE id = ? AND board_id = ?)
                            ) AS valid
                            """,
                    rs -> rs.getBoolean("valid"),
                    columnId.value(), boardId.value(),
                    taskTypeId.value(), boardId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new TaskIntegrityChecker.Failure(e);
        }
    }
}
