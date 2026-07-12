package fr.esgi.fx.kanban.domain.purchase.ports;

import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;

import java.util.Optional;

/**
 * Port for persisting and retrieving {@link BoardPurchase} aggregates.
 */
public interface BoardPurchaseRepository {

    /** Inserts a new purchase. */
    void insert(BoardPurchase purchase);

    /** Finds a purchase by its identity. */
    Optional<BoardPurchase> findById(PurchaseId id);

    /** Persists status changes of an existing purchase (and its emitted events). */
    void save(BoardPurchase purchase);

    /** Thrown when a purchase cannot be persisted or read. */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
