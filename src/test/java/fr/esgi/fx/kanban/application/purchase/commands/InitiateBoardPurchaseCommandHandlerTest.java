package fr.esgi.fx.kanban.application.purchase.commands;

import fr.esgi.fx.kanban.application.purchase.InMemoryBoardPurchaseRepository;
import fr.esgi.fx.kanban.application.purchase.ports.CheckoutGateway;
import fr.esgi.fx.kanban.application.user.InMemoryUserQueryRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.exceptions.PurchaseException;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.CheckoutSession;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InitiateBoardPurchaseCommandHandler Unit Tests")
class InitiateBoardPurchaseCommandHandlerTest {

    private InMemoryBoardPurchaseRepository purchaseRepository;
    private InMemoryUserQueryRepository userQueryRepository;
    private CheckoutGateway checkoutGateway;
    private InitiateBoardPurchaseCommandHandler handler;

    private UserId existingUserId;
    private BoardTitle boardTitle;
    private Color boardColor;

    @BeforeEach
    void setUp() {
        purchaseRepository = new InMemoryBoardPurchaseRepository();
        userQueryRepository = new InMemoryUserQueryRepository();
        
        checkoutGateway = (purchaseId, boardId, customerEmail) -> 
                new CheckoutSession("https://checkout.stripe.com/pay/" + purchaseId.toString());

        handler = new InitiateBoardPurchaseCommandHandler(
                purchaseRepository,
                checkoutGateway,
                userQueryRepository
        );

        existingUserId = UserId.generate();
        userQueryRepository.add(existingUserId, "buyer@example.com", "Buyer");
        boardTitle = BoardTitle.fromString("Project Kanban");
        boardColor = Color.fromString("#FF00FF");
    }

    @Test
    @DisplayName("Should successfully initiate purchase and return stripe checkout URL")
    void shouldInitiatePurchaseSuccessfully() {
        InitiateBoardPurchaseCommand command = new InitiateBoardPurchaseCommand(existingUserId, boardTitle, boardColor);

        String redirectUrl = handler.handle(command);

        assertNotNull(redirectUrl);
        assertTrue(redirectUrl.startsWith("https://checkout.stripe.com/pay/"));

        // Verify that the purchase aggregate was persisted with status PENDING
        String purchaseIdStr = redirectUrl.substring(redirectUrl.lastIndexOf("/") + 1);
        PurchaseId purchaseId = PurchaseId.fromString(purchaseIdStr);

        Optional<BoardPurchase> purchaseOpt = purchaseRepository.findById(purchaseId);
        assertTrue(purchaseOpt.isPresent());

        BoardPurchase purchase = purchaseOpt.get();
        assertEquals(existingUserId, purchase.userId());
        assertEquals(boardTitle, purchase.title());
        assertEquals(boardColor, purchase.color());
        assertEquals(PurchaseStatus.PENDING, purchase.status());
    }

    @Test
    @DisplayName("Should throw UnknownUser exception when buying user does not exist")
    void shouldThrowUnknownUserWhenUserNotFound() {
        UserId unknownUserId = UserId.generate();
        InitiateBoardPurchaseCommand command = new InitiateBoardPurchaseCommand(unknownUserId, boardTitle, boardColor);

        assertThrows(PurchaseException.UnknownUser.class, () -> handler.handle(command));
    }
}
