package fr.esgi.fx.kanban.application.purchase.commands;

import fr.esgi.fx.kanban.application.shared.commands.Command;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;

/**
 * Command to confirm the payment of a purchase.
 *
 * @param purchaseId the purchase to confirm.
 */
public record ConfirmBoardPurchaseCommand(PurchaseId purchaseId) implements Command {
}
