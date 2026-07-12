package fr.esgi.fx.kanban.infrastructure.purchase.adapters;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import fr.esgi.fx.kanban.application.purchase.ports.CheckoutGateway;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.CheckoutSession;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;

public final class StripeCheckoutGateway implements CheckoutGateway {

    private final String boardPriceId;
    private final String successUrl;
    private final String cancelUrl;

    public StripeCheckoutGateway(String secretKey, String boardPriceId, String successUrl, String cancelUrl) {
        Stripe.apiKey = secretKey;
        this.boardPriceId = boardPriceId;
        this.successUrl = successUrl;
        this.cancelUrl = cancelUrl;
    }

    @Override
    public CheckoutSession createSession(PurchaseId purchaseId, BoardId boardId, Email customerEmail) {
        try {
            SessionCreateParams.Builder params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setClientReferenceId(purchaseId.toString())
                    .setSuccessUrl(successUrl + "?board_id=" + boardId)
                    .setCancelUrl(cancelUrl)
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity(1L)
                                    .setPrice(boardPriceId)
                                    .build());

            if (customerEmail != null) {
                params.setCustomerEmail(customerEmail.value());
            }

            Session session = Session.create(params.build());
            return new CheckoutSession(session.getUrl());
        } catch (StripeException e) {
            throw new CheckoutGateway.Failure(e);
        }
    }
}
