package fr.esgi.fx.kanban.domain.purchase.valueobjects;

/**
 * A created checkout session.
 *
 * @param redirectUrl hosted payment page URL to redirect the customer to.
 */
public record CheckoutSession(String redirectUrl) {
}
