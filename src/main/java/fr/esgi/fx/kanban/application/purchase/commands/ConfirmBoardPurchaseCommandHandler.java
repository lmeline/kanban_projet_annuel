package fr.esgi.fx.kanban.application.purchase.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.exceptions.PurchaseException;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;

/**
 * Confirms a purchase's payment: marks it CONFIRMED and saves it. The {@code save}
 * persists the emitted {@code BoardPurchaseConfirmedEvent} to the outbox, from
 * which a listener creates the paid-for board. Idempotent.
 */
public final class ConfirmBoardPurchaseCommandHandler implements CommandHandler<ConfirmBoardPurchaseCommand> {

    private final BoardPurchaseRepository purchaseRepository;

    public ConfirmBoardPurchaseCommandHandler(BoardPurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public void handle(ConfirmBoardPurchaseCommand command) {
        BoardPurchase purchase = purchaseRepository.findById(command.purchaseId())
                .orElseThrow(() -> new PurchaseException.NotFound(command.purchaseId()));

        purchase.confirm();
        purchaseRepository.save(purchase);
    }
}
