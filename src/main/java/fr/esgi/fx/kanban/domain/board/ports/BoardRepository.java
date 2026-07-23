package fr.esgi.fx.kanban.domain.board.ports;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

import java.util.Optional;

/**
 * Port for persisting and retrieving {@link Board} aggregates on the write side.
 * Implementations live in the infrastructure layer.
 *
 * <p>The surface is intentionally minimal at this stage; additional operations
 * (create, isTitleAvailable, delete, ...) are introduced alongside the use cases
 * that require them.</p>
 */
public interface BoardRepository {

    /**
     * Retrieves a Board aggregate by its identity.
     *
     * @param boardId the board identity.
     * @return the aggregate if found, empty otherwise.
     */
    Optional<Board> findById(BoardId boardId) throws BoardException.RepositoryFailure;

    /**
     * Persists a brand new Board aggregate.
     *
     * @param board the aggregate to insert.
     */
    void create(Board board) throws BoardException.RepositoryFailure;

    /**
     * Persists changes applied to an existing Board aggregate.
     *
     * @param board the aggregate whose state must be saved.
     */
    void save(Board board) throws BoardException.RepositoryFailure;
}
