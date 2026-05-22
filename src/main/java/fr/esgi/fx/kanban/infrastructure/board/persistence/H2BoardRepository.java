package fr.esgi.fx.kanban.infrastructure.board.persistence;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;
import lombok.NonNull;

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
                        board.id().toLong()
                );

                database.batch(
                        conn,
                        "UPDATE columns SET label = ?, color = ?, position = ? WHERE id = ?",
                        board.columns(),
                        (stmt, c) -> {
                            stmt.setString(1, c.label().value());
                            stmt.setString(2, c.color().value());
                            stmt.setInt(3, c.position().value());
                            stmt.setLong(4, c.id().toLong());
                        }
                );

                syncTaskTypes(conn, board.id(), board.taskTypes());
            });
        } catch (DatabaseException e) {
            throw new BoardException.RepositoryFailure(e);
        }
    }

    private void syncTaskTypes(Connection conn, BoardId boardId, List<TaskType> taskTypes) throws SQLException {
        String concatenedIds = taskTypes.stream()
                .map(tt -> Long.toString(tt.id().toLong()))
                .collect(Collectors.joining(","));

        database.update(conn,
                "DELETE FROM task_types WHERE board_id = ? AND id NOT IN ("+concatenedIds+")",
                boardId.toLong()
        );

        database.batch(
                conn,
                "MERGE INTO task_types (id, label, color, board_id) KEY(id) VALUES (?, ?, ?, ?)",
                taskTypes,
                (stmt, tt) -> {
                    stmt.setLong(1, tt.id().toLong());
                    stmt.setString(2, tt.label().value());
                    stmt.setString(3, tt.color().value());
                    stmt.setLong(4, boardId.toLong());
                }
        );
    }

    @Override
    public Optional<Board> findById(@NonNull BoardId boardId) {
        try {
            return database.queryOne(
                    "SELECT * FROM v_board_aggregate WHERE id = ?",
                    BoardRowMapper::toAggregate,
                    boardId.toLong()
            );
        } catch (DatabaseException e) {
            throw new BoardException.RepositoryFailure(e);
        }
    }
}
