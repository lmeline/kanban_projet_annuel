package fr.esgi.fx.kanban.domain.board.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;

/**
 * Domain lookup port answering whether a task type or column is referenced
 * by any task in the system. Used by command handlers to decide whether a
 * removal is safe before delegating to the aggregate.
 *
 * <p>This port is intentionally a pure query: it never decides nor signals a
 * business outcome. The handler interprets the boolean and throws the relevant
 * domain exception ({@link fr.esgi.fx.kanban.domain.board.exceptions.BoardException.TaskTypeHasDependencies}
 * or {@link fr.esgi.fx.kanban.domain.board.exceptions.BoardException.ColumnHasDependencies})
 * when needed.</p>
 */
public interface TaskDependenciesChecker {

    /**
     * @return {@code true} if at least one task references this task type
     *         (i.e. the task type cannot be safely removed),
     *         {@code false} otherwise.
     */
    boolean taskTypeHasDependencies(TaskTypeId taskTypeId);

    /**
     * @return {@code true} if at least one task references this column
     *         (i.e. the column cannot be safely removed),
     *         {@code false} otherwise.
     */
    boolean columnHasDependencies(ColumnId columnId);

    /**
     * Thrown when the underlying persistence query fails.
     * Wraps the original cause so it can be inspected upstream.
     */
    final class Failed extends RuntimeException {
        public Failed(Throwable cause) { super(cause); }
    }
}
