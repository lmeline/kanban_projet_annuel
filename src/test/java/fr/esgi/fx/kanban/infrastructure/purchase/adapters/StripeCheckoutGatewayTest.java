package fr.esgi.fx.kanban.infrastructure.purchase.adapters;

import fr.esgi.fx.kanban.application.purchase.ports.CheckoutGateway;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StripeCheckoutGateway Unit Tests")
class StripeCheckoutGatewayTest {

    @Test
    @DisplayName("Should attempt to contact Stripe and wrap StripeException in CheckoutGateway.Failure")
    void shouldWrapStripeException() {
        StripeCheckoutGateway gateway = new StripeCheckoutGateway(
                "sk_test_invalid",
                "price_12345",
                "http://localhost:8080/success",
                "http://localhost:8080/cancel"
        );

        PurchaseId purchaseId = PurchaseId.generate();
        BoardId boardId = BoardId.generate();
        Email email = Email.fromString("test@example.com");

        assertThrows(CheckoutGateway.Failure.class, () ->
                gateway.createSession(purchaseId, boardId, email)
        );
    }
}
