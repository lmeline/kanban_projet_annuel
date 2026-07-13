package fr.esgi.fx.kanban.application.purchase.commands;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.exceptions.PurchaseException;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.application.purchase.ports.CheckoutGateway;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.CheckoutSession;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;

/**
 * Starts a board purchase: validates the buyer exists, persists a PENDING
 * {@link BoardPurchase}, opens a checkout session (prefilled with the buyer's
 * email), and returns the redirect URL. The board itself is created later, once
 * the payment is confirmed.
 *
 * <p>The purchase is persisted <em>before</em> the checkout is opened so the later
 * webhook always finds it; a checkout failure just leaves an inert PENDING purchase.</p>
 */
public final class InitiateBoardPurchaseCommandHandler
        implements ResultingCommandHandler<InitiateBoardPurchaseCommand, String> {

    private final BoardPurchaseRepository purchaseRepository;
    private final CheckoutGateway checkoutGateway;
    private final UserQueryRepository userQueryRepository;

    public InitiateBoardPurchaseCommandHandler(
            BoardPurchaseRepository purchaseRepository,
            CheckoutGateway checkoutGateway,
            UserQueryRepository userQueryRepository
    ) {
        this.purchaseRepository = purchaseRepository;
        this.checkoutGateway = checkoutGateway;
        this.userQueryRepository = userQueryRepository;
    }

    @Override
    public String handle(InitiateBoardPurchaseCommand command) {
        UserReadModel buyer = userQueryRepository.retrieveUser(command.userId())
                .orElseThrow(() -> new PurchaseException.UnknownUser(command.userId()));

        BoardPurchase purchase = BoardPurchase.start(command.userId(), command.title(), command.color());
        purchaseRepository.insert(purchase);

        CheckoutSession session = checkoutGateway.createSession(purchase.id(), purchase.boardId(), Email.fromString(buyer.email()));
        return session.redirectUrl();
    }
}
