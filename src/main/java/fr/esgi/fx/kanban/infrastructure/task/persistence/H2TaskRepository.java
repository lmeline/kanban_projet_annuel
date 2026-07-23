package fr.esgi.fx.kanban.infrastructure.task.persistence;

import fr.esgi.fx.kanban.application.task.ports.TaskMovementRecorder;
import fr.esgi.fx.kanban.domain.board.ports.MemberAssignmentCleaner;
import fr.esgi.fx.kanban.domain.board.ports.TaskDependenciesChecker;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;
import fr.esgi.fx.kanban.domain.task.Attachment;
import fr.esgi.fx.kanban.domain.task.Comment;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;
import fr.esgi.fx.kanban.domain.task.valueobjects.Content;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.OutboxWriter;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class H2TaskRepository extends H2Repository
        implements TaskRepository, TaskDependenciesChecker, MemberAssignmentCleaner, TaskMovementRecorder {
    private final OutboxWriter outboxWriter;

    public H2TaskRepository(JdbcTemplate database, OutboxWriter outboxWriter) {
        super(database);
        this.outboxWriter = outboxWriter;
    }

    @Override
    public Optional<Task> findById(TaskId taskId) {
        try {
            return database.queryOne(
                    "SELECT * FROM v_task_aggregate WHERE id = ?",
                    TaskRowMapper::toAggregate,
                    taskId.value()
            );
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }

    @Override
    public void create(Task task) {
        try {
            database.transaction(conn -> {
                database.update(
                        conn,
                        """
                                INSERT INTO tasks
                                    (id, title, content, priority, position, board_id, task_type_id, column_id, assignee_id)
                                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                                """,
                        task.id().value(),
                        task.title().value(),
                        task.content().map(Content::value).orElse(null),
                        task.priority().toString(),
                        task.position().value(),
                        task.boardId().value(),
                        task.taskTypeId().value(),
                        task.columnId().value(),
                        task.assigneeId().map(uid -> (Object) uid.value()).orElse(null)
                );
                syncAttachments(conn, task.id(), task.attachments());
                syncComments(conn, task.id(), task.comments());
                outboxWriter.write(conn, task.pullEvents());
            });
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }

    @Override
    public void save(Task task) {
        try {
            database.transaction(conn -> {
                database.update(
                        conn,
                        """
                                UPDATE tasks
                                SET title = ?, content = ?, priority = ?, position = ?,
                                    task_type_id = ?, column_id = ?, assignee_id = ?
                                WHERE id = ?
                                """,
                        task.title().value(),
                        task.content().map(Content::value).orElse(null),
                        task.priority().toString(),
                        task.position().value(),
                        task.taskTypeId().value(),
                        task.columnId().value(),
                        task.assigneeId().map(uid -> (Object) uid.value()).orElse(null),
                        task.id().value()
                );
                syncAttachments(conn, task.id(), task.attachments());
                syncComments(conn, task.id(), task.comments());
                outboxWriter.write(conn, task.pullEvents());
            });
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }

    @Override
    public void delete(TaskId taskId) {
        try {
            database.update("DELETE FROM tasks WHERE id = ?", taskId.value());
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }

    @Override
    public Position positionBetween(ColumnId columnId, TaskId before, TaskId after) {
        try {
            Double beforePos = before != null ? lookupPosition(before) : null;
            Double afterPos  = after  != null ? lookupPosition(after)  : null;

            if (beforePos == null && afterPos != null) {
                beforePos = findPredecessor(columnId, afterPos);
            } else if (afterPos == null && beforePos != null) {
                afterPos = findSuccessor(columnId, beforePos);
            } else if (beforePos == null) {
                beforePos = findLast(columnId);
            }

            return Position.between(
                    beforePos != null ? Position.of(beforePos) : null,
                    afterPos  != null ? Position.of(afterPos)  : null
            );
        } catch (DatabaseException e) {
            throw new TaskException.RepositoryFailure(e);
        }
    }

    /*----------------------------------------
        Position lookups
     ---------------------------------------*/

    private Double lookupPosition(TaskId id) {
        return database.queryOne(
                "SELECT position FROM tasks WHERE id = ?",
                rs -> rs.getDouble("position"),
                id.value()
        ).orElse(null);
    }

    private Double findPredecessor(ColumnId columnId, double anchor) {
        return database.queryOne(
                "SELECT position FROM tasks WHERE column_id = ? AND position < ? ORDER BY position DESC LIMIT 1",
                rs -> rs.getDouble("position"),
                columnId.value(), anchor
        ).orElse(null);
    }

    private Double findSuccessor(ColumnId columnId, double anchor) {
        return database.queryOne(
                "SELECT position FROM tasks WHERE column_id = ? AND position > ? ORDER BY position ASC LIMIT 1",
                rs -> rs.getDouble("position"),
                columnId.value(), anchor
        ).orElse(null);
    }

    private Double findLast(ColumnId columnId) {
        return database.queryOne(
                "SELECT position FROM tasks WHERE column_id = ? ORDER BY position DESC LIMIT 1",
                rs -> rs.getDouble("position"),
                columnId.value()
        ).orElse(null);
    }

    /*----------------------------------------
        Sub-collection synchronisation
     ---------------------------------------*/

    private void syncAttachments(Connection conn, TaskId taskId, List<Attachment> attachments) throws SQLException {
        String quotedIds = attachments.stream()
                .map(a -> "'" + a.id().value() + "'")
                .collect(Collectors.joining(","));

        String deleteSql = quotedIds.isEmpty()
                ? "DELETE FROM attachments WHERE related_task_id = ?"
                : "DELETE FROM attachments WHERE related_task_id = ? AND id NOT IN (" + quotedIds + ")";

        database.update(conn, deleteSql, taskId.value());

        database.batch(
                conn,
                "MERGE INTO attachments (id, filepath, file_name, uploaded_by_id, related_task_id) KEY(id) VALUES (?, ?, ?, ?, ?)",
                attachments,
                (stmt, a) -> {
                    stmt.setObject(1, a.id().value());
                    stmt.setString(2, a.filepath());
                    stmt.setString(3, a.fileName().value());
                    stmt.setObject(4, a.uploadedById().value());
                    stmt.setObject(5, taskId.value());
                }
        );
    }

    private void syncComments(Connection conn, TaskId taskId, List<Comment> comments) throws SQLException {
        String quotedIds = comments.stream()
                .map(c -> "'" + c.id().value() + "'")
                .collect(Collectors.joining(","));

        String deleteSql = quotedIds.isEmpty()
                ? "DELETE FROM comments WHERE task_id = ?"
                : "DELETE FROM comments WHERE task_id = ? AND id NOT IN (" + quotedIds + ")";

        database.update(conn, deleteSql, taskId.value());

        database.batch(
                conn,
                "MERGE INTO comments (id, content, author_id, task_id) KEY(id) VALUES (?, ?, ?, ?)",
                comments,
                (stmt, c) -> {
                    stmt.setObject(1, c.id().value());
                    stmt.setString(2, c.content().value());
                    stmt.setObject(3, c.authorId().value());
                    stmt.setObject(4, taskId.value());
                }
        );
    }

    /*----------------------------------------
        TaskDependenciesChecker
     ---------------------------------------*/

    @Override
    public boolean taskTypeHasDependencies(TaskTypeId taskTypeId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM tasks WHERE task_type_id = ?)",
                    rs -> rs.getBoolean(1),
                    taskTypeId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new TaskDependenciesChecker.Failed(e);
        }
    }

    @Override
    public boolean columnHasDependencies(ColumnId columnId) {
        try {
            return database.queryOne(
                    "SELECT EXISTS(SELECT 1 FROM tasks WHERE column_id = ?)",
                    rs -> rs.getBoolean(1),
                    columnId.value()
            ).orElse(false);
        } catch (DatabaseException e) {
            throw new TaskDependenciesChecker.Failed(e);
        }
    }

    /*----------------------------------------
        MemberAssignmentCleaner
     ---------------------------------------*/

    @Override
    public void unassignRelatedTasks(BoardId boardId, UserId memberId) {
        try {
            database.update(
                    "UPDATE tasks SET assignee_id = NULL WHERE board_id = ? AND assignee_id = ?",
                    boardId.value(),
                    memberId.value()
            );
        } catch (DatabaseException e) {
            throw new MemberAssignmentCleaner.Failed(e);
        }
    }

    /*----------------------------------------
        TaskMovementRecorder
     ---------------------------------------*/

    @Override
    public void record(TaskId taskId, ColumnId fromColumnId, ColumnId toColumnId, UserId actorId) {
        try {
            database.update(
                    "INSERT INTO task_column_transitions (id, task_id, from_column_id, to_column_id, actor_id) VALUES (?, ?, ?, ?, ?)",
                    Identifiers.generate(),
                    taskId.value(),
                    fromColumnId != null ? fromColumnId.value() : null,
                    toColumnId.value(),
                    actorId.value()
            );
        } catch (DatabaseException e) {
            throw new TaskMovementRecorder.Failure(e);
        }
    }

}
