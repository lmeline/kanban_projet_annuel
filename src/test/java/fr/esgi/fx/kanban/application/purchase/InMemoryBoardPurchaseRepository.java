package fr.esgi.fx.kanban.application.purchase;

import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBoardPurchaseRepository implements BoardPurchaseRepository {

    private final Map<PurchaseId, BoardPurchase> store = new HashMap<>();

    @Override
    public void insert(BoardPurchase purchase) {
        store.put(purchase.id(), purchase);
    }

    @Override
    public Optional<BoardPurchase> findById(PurchaseId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void save(BoardPurchase purchase) {
        store.put(purchase.id(), purchase);
    }
}
