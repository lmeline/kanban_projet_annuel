package fr.esgi.fx.kanban.application.purchase.commands;

import fr.esgi.fx.kanban.application.purchase.InMemoryBoardPurchaseRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.events.BoardPurchaseConfirmedEvent;
import fr.esgi.fx.kanban.domain.purchase.exceptions.PurchaseException;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConfirmBoardPurchaseCommandHandler Unit Tests")
class ConfirmBoardPurchaseCommandHandlerTest {

    private InMemoryBoardPurchaseRepository purchaseRepository;
    private ConfirmBoardPurchaseCommandHandler handler;

    @BeforeEach
    void setUp() {
        purchaseRepository = new InMemoryBoardPurchaseRepository();
        handler = new ConfirmBoardPurchaseCommandHandler(purchaseRepository);
    }

    @Test
    @DisplayName("Should successfully confirm payment and transition status to CONFIRMED")
    void shouldConfirmPaymentSuccessfully() {
        // Given
        BoardPurchase purchase = BoardPurchase.start(
                UserId.generate(),
                BoardTitle.fromString("Premium Board"),
                Color.fromString("#00FF00")
        );
        purchaseRepository.insert(purchase);
        assertEquals(PurchaseStatus.PENDING, purchase.status());

        // When
        ConfirmBoardPurchaseCommand command = new ConfirmBoardPurchaseCommand(purchase.id());
        handler.handle(command);

        // Then
        BoardPurchase updatedPurchase = purchaseRepository.findById(purchase.id()).orElseThrow();
        assertEquals(PurchaseStatus.CONFIRMED, updatedPurchase.status());
        
        // Event should be generated on the aggregate
        var events = updatedPurchase.pullEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof BoardPurchaseConfirmedEvent);
    }

    @Test
    @DisplayName("Should throw NotFound exception when purchase id does not exist")
    void shouldThrowNotFoundWhenPurchaseDoesNotExist() {
        PurchaseId nonExistentId = PurchaseId.generate();
        ConfirmBoardPurchaseCommand command = new ConfirmBoardPurchaseCommand(nonExistentId);

        assertThrows(PurchaseException.NotFound.class, () -> handler.handle(command));
    }
}
