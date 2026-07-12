package fr.esgi.fx.kanban.domain.purchase;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.events.BoardPurchaseConfirmedEvent;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.events.DomainEvent;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate root for the purchase of a board. It carries the data of the board to
 * be created (buyer, title, color) and the identity the board will have once
 * created ({@code boardId}, generated upfront so the buyer can be redirected to it
 * after payment). Once payment is confirmed it emits a
 * {@link BoardPurchaseConfirmedEvent} so the board is materialized by a listener.
 */
public final class BoardPurchase {

    private final PurchaseId id;
    private final BoardId boardId;
    private final UserId userId;
    private final BoardTitle title;
    private final Color color;
    private PurchaseStatus status;

    private final List<DomainEvent> events = new ArrayList<>();

    private BoardPurchase(PurchaseId id, BoardId boardId, UserId userId, BoardTitle title, Color color, PurchaseStatus status) {
        this.id = id;
        this.boardId = boardId;
        this.userId = userId;
        this.title = title;
        this.color = color;
        this.status = status;
    }

    /** Starts a new purchase in the PENDING state, generating its own identity and the future board's. */
    public static BoardPurchase start(UserId userId, BoardTitle title, Color color) {
        return new BoardPurchase(PurchaseId.generate(), BoardId.generate(), userId, title, color, PurchaseStatus.PENDING);
    }

    /** Rehydrates a purchase from persistence. */
    public static BoardPurchase restore(PurchaseId id, BoardId boardId, UserId userId, BoardTitle title, Color color, PurchaseStatus status) {
        return new BoardPurchase(id, boardId, userId, title, color, status);
    }

    /**
     * Confirms the payment and emits {@link BoardPurchaseConfirmedEvent}. Idempotent:
     * a purchase already CONFIRMED is left untouched and emits nothing (safe under
     * at-least-once webhook delivery).
     */
    public void confirm() {
        if (this.status == PurchaseStatus.CONFIRMED) return;
        this.status = PurchaseStatus.CONFIRMED;
        this.events.add(BoardPurchaseConfirmedEvent.create(boardId, userId, title, color));
    }

    /** Pulls and clears the events accumulated since the last pull. */
    public List<DomainEvent> pullEvents() {
        List<DomainEvent> pulled = List.copyOf(events);
        events.clear();
        return pulled;
    }

    public PurchaseId id() { return id; }

    public BoardId boardId() { return boardId; }

    public UserId userId() { return userId; }

    public BoardTitle title() { return title; }

    public Color color() { return color; }

    public PurchaseStatus status() { return status; }
}
