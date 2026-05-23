package fr.esgi.fx.kanban.infrastructure.shared.config;

import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Simple JDBC wrapper to simplify database operations and resource management.
 * Provides a clean API for queries, updates, and transactions using functional interfaces.
 */
public class JdbcTemplate {

    private final DataSource pool;

    public JdbcTemplate(DataSource pool) {
        this.pool = pool;
    }

    /**
     * Executes a query expected to return at most one result.
     * 
     * @param sql    The SQL query.
     * @param mapper The function to map the ResultSet row to an object.
     * @param params Query parameters.
     * @param <T>    The result type.
     * @return An Optional containing the result if found.
     * @throws DatabaseException.QueryFailed if an SQL error occurs.
     */
    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection conn = pool.getConnection();
             PreparedStatement stmt = buildStatement(conn, sql, params)) {
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) return Optional.empty();
            return Optional.of(mapper.map(rs));
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException.QueryFailed(sql, e);
        }
    }

    /**
     * Executes a query returning a list of results.
     */
    public <T> List<T> queryMany(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection conn = pool.getConnection();
             PreparedStatement stmt = buildStatement(conn, sql, params)) {
            ResultSet rs = stmt.executeQuery();
            List<T> results = new ArrayList<>();
            while (rs.next()) results.add(mapper.map(rs));
            return results;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException.QueryFailed(sql, e);
        }
    }

    /**
     * Executes an UPDATE, INSERT, or DELETE statement.
     * 
     * @return The number of rows affected.
     */
    public int update(String sql, Object... params) {
        try (Connection conn = pool.getConnection();
             PreparedStatement stmt = buildStatement(conn, sql, params)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException.QueryFailed(sql, e);
        }
    }

    /**
     * Variant of update that uses an existing connection (for transactions).
     */
    public int update(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = buildStatement(conn, sql, params)) {
            return stmt.executeUpdate();
        }
    }

    /**
     * Executes an INSERT and retrieves the auto-generated primary key.
     * 
     * @return The generated Long ID.
     * @throws DatabaseException.GeneratedKeyFailed if no key was generated.
     */
    public Long insert(String sql, Object... params) {
        try (Connection conn = pool.getConnection();
             PreparedStatement stmt = buildStatementWithKeys(conn, sql, params)) {
            stmt.executeUpdate();
            return extractGeneratedKey(stmt);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException.QueryFailed(sql, e);
        }
    }

    /**
     * Variant of insert that uses an existing connection.
     */
    public Long insert(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = buildStatementWithKeys(conn, sql, params)) {
            stmt.executeUpdate();
            return extractGeneratedKey(stmt);
        }
    }

    /**
     * Executes a batch update for a list of items.
     */
    public <T> void batch(Connection conn, String sql, List<T> items, BatchMapper<T> mapper) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (T item : items) {
                mapper.map(stmt, item);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    /**
     * Wraps multiple operations in a single database transaction.
     * Ensures atomic commit or rollback.
     */
    public void transaction(TransactionCallback callback) {
        try (Connection conn = pool.getConnection()) {
            conn.setAutoCommit(false);
            try {
                callback.execute(conn);
                conn.commit();
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                if (e instanceof RuntimeException re) throw re;
                throw new DatabaseException.QueryFailed("transaction", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException.QueryFailed("transaction", e);
        }
    }

    // --- Helpers ---

    private PreparedStatement buildStatement(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(sql);
        setParams(stmt, params);
        return stmt;
    }

    private PreparedStatement buildStatementWithKeys(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        setParams(stmt, params);
        return stmt;
    }

    private void setParams(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
    }

    private Long extractGeneratedKey(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) return keys.getLong(1);
            throw new DatabaseException.GeneratedKeyFailed();
        }
    }

    // --- Functional interfaces ---

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    public interface BatchMapper<T> {
        void map(PreparedStatement stmt, T item) throws SQLException;
    }

    @FunctionalInterface
    public interface TransactionCallback {
        void execute(Connection conn) throws SQLException;
    }
}
