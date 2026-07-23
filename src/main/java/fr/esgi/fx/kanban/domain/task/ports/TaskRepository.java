package fr.esgi.fx.kanban.domain.task.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

import java.util.Optional;

/**
 * Port for persisting and retrieving {@link Task} aggregates on the write side.
 * Implementations live in the infrastructure layer.
 *
 * <p>The surface stays small: identity lookup, creation, persistence of changes, and
 * the fractional-indexing helper {@link #positionBetween(ColumnId, TaskId, TaskId)}
 * which the application layer uses to translate a "drop between these two tasks" intent
 * coming from the UI into a concrete {@link Position} — taking into account real
 * neighbours that may not be visible to the front (filtered views, lazy loading).</p>
 */
public interface TaskRepository {

    /**
     * Retrieves a Task aggregate by its identity, fully hydrated with its comments
     * and attachments.
     *
     * @param taskId the task identity.
     * @return the aggregate if found, empty otherwise.
     */
    Optional<Task> findById(TaskId taskId) throws TaskException.RepositoryFailure;

    /**
     * Persists a brand new Task. Fails if a task with the same identity already exists
     * or if its (title, board) uniqueness constraint is violated.
     *
     * @param task the freshly created aggregate.
     */
    void create(Task task) throws TaskException.RepositoryFailure;

    /**
     * Persists changes applied to an existing Task aggregate, including the addition
     * or removal of its comments and attachments.
     *
     * @param task the aggregate whose state must be saved.
     */
    void save(Task task) throws TaskException.RepositoryFailure;

    /**
     * Removes a Task aggregate from persistence. The cascade on the underlying
     * foreign keys deletes the related comments, attachments and column transitions.
     *
     * @param taskId the task identity.
     */
    void delete(TaskId taskId) throws TaskException.RepositoryFailure;

    /**
     * Computes a fractional {@link Position} strictly between two tasks of a given
     * column. Either bound may be {@code null} to represent "no neighbour on that side"
     * (the front asked to drop at the top, at the bottom, or in an empty filtered view).
     *
     * <p>The implementation snaps to the real immediate neighbours in the full,
     * non-filtered task list so the resulting position stays consistent even when the
     * caller's view is partial.</p>
     *
     * @param columnId target column.
     * @param before   id of the task above the drop in the user view, or {@code null}.
     * @param after    id of the task below the drop in the user view, or {@code null}.
     * @return a position that is strictly between the two real bounds.
     */
    Position positionBetween(ColumnId columnId, TaskId before, TaskId after) throws TaskException.RepositoryFailure;
}
