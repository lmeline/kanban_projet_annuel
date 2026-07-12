package fr.esgi.fx.kanban.domain.purchase;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.events.BoardPurchaseConfirmedEvent;
import fr.esgi.fx.kanban.domain.purchase.exceptions.PurchaseException;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.events.DomainEvent;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BoardPurchase Domain Unit Tests")
class BoardPurchaseTest {

    @Test
    @DisplayName("Should start a PENDING purchase with generated IDs")
    void testStartPurchase() {
        UserId userId = UserId.generate();
        BoardTitle title = BoardTitle.fromString("Main Kanban");
        Color color = Color.fromString("#FF5733");

        BoardPurchase purchase = BoardPurchase.start(userId, title, color);

        assertNotNull(purchase.id());
        assertNotNull(purchase.boardId());
        assertEquals(userId, purchase.userId());
        assertEquals(title, purchase.title());
        assertEquals(color, purchase.color());
        assertEquals(PurchaseStatus.PENDING, purchase.status());
        assertTrue(purchase.pullEvents().isEmpty());
    }

    @Test
    @DisplayName("Should restore purchase from persistence correctly")
    void testRestorePurchase() {
        PurchaseId purchaseId = PurchaseId.generate();
        BoardId boardId = BoardId.generate();
        UserId userId = UserId.generate();
        BoardTitle title = BoardTitle.fromString("Archived");
        Color color = Color.fromString("#123456");
        PurchaseStatus status = PurchaseStatus.CONFIRMED;

        BoardPurchase purchase = BoardPurchase.restore(purchaseId, boardId, userId, title, color, status);

        assertEquals(purchaseId, purchase.id());
        assertEquals(boardId, purchase.boardId());
        assertEquals(userId, purchase.userId());
        assertEquals(title, purchase.title());
        assertEquals(color, purchase.color());
        assertEquals(PurchaseStatus.CONFIRMED, purchase.status());
    }

    @Test
    @DisplayName("Should confirm purchase, transition status, and emit event exactly once")
    void testConfirmPurchaseIdempotency() {
        UserId userId = UserId.generate();
        BoardTitle title = BoardTitle.fromString("Project X");
        Color color = Color.fromString("#000000");

        BoardPurchase purchase = BoardPurchase.start(userId, title, color);

        // First confirmation
        purchase.confirm();
        assertEquals(PurchaseStatus.CONFIRMED, purchase.status());

        List<DomainEvent> events = purchase.pullEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof BoardPurchaseConfirmedEvent);

        BoardPurchaseConfirmedEvent event = (BoardPurchaseConfirmedEvent) events.get(0);
        assertEquals(purchase.boardId(), event.boardId());
        assertEquals(userId, event.userId());
        assertEquals(title, event.title());
        assertEquals(color, event.color());
        assertNotNull(event.id());

        // Subsequent confirmation (idempotent check)
        purchase.confirm();
        assertEquals(PurchaseStatus.CONFIRMED, purchase.status());
        assertTrue(purchase.pullEvents().isEmpty());
    }

    @Test
    @DisplayName("Should validate PurchaseId constraints")
    void testPurchaseId() {
        UUID uuid = UUID.randomUUID();
        PurchaseId id1 = PurchaseId.fromUuid(uuid);
        assertEquals(uuid, id1.value());
        assertEquals(uuid.toString(), id1.toString());

        PurchaseId id2 = PurchaseId.fromString(uuid.toString());
        assertEquals(id1, id2);
        assertEquals(id1.hashCode(), id2.hashCode());

        assertThrows(IdentifierException.NullValue.class, () -> new PurchaseId(null));
    }

    @Test
    @DisplayName("Should instantiate domain purchase exceptions correctly")
    void testExceptions() {
        UserId userId = UserId.generate();
        PurchaseException.UnknownUser unknownUserEx = new PurchaseException.UnknownUser(userId);
        assertTrue(unknownUserEx.getMessage().contains(userId.toString()));

        PurchaseId purchaseId = PurchaseId.generate();
        PurchaseException.NotFound notFoundEx = new PurchaseException.NotFound(purchaseId);
        assertTrue(notFoundEx.getMessage().contains(purchaseId.toString()));

        RuntimeException cause = new RuntimeException("DB offline");
        BoardPurchaseRepository.Failure repoFailure = new BoardPurchaseRepository.Failure(cause);
        assertEquals(cause, repoFailure.getCause());
    }

    @Test
    @DisplayName("Should cover PurchaseStatus enum")
    void testPurchaseStatusEnum() {
        assertEquals(2, PurchaseStatus.values().length);
        assertEquals(PurchaseStatus.PENDING, PurchaseStatus.valueOf("PENDING"));
        assertEquals(PurchaseStatus.CONFIRMED, PurchaseStatus.valueOf("CONFIRMED"));
    }
}
