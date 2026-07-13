package fr.esgi.fx.kanban.application.purchase.ports;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.CheckoutSession;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;

/**
 * Outgoing port to the external payment provider for opening a checkout. The
 * adapter (Stripe, ...) owns the price, redirect URLs and provider vocabulary; it
 * only needs the purchase identity to correlate the later confirmation.
 */
public interface CheckoutGateway {

    /**
     * Opens a hosted checkout session for the given purchase and returns its
     * redirect URL. The adapter tags the session with the purchase id so the
     * webhook can be correlated back to it.
     *
     * @param purchaseId    the purchase to pay for (correlation key).
     * @param boardId       the future board's id, used to redirect there after payment.
     * @param customerEmail the buyer's email, pre-filled on the payment page (nullable).
     */
    CheckoutSession createSession(PurchaseId purchaseId, BoardId boardId, Email customerEmail);

    /** Thrown when the provider rejects or fails the request. */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
