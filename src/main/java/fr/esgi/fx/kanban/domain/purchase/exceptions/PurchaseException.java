package fr.esgi.fx.kanban.domain.purchase.exceptions;

import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Base class for domain exceptions raised by the BoardPurchase aggregate.
 */
public class PurchaseException extends RuntimeException {

    protected PurchaseException(String message) {
        super(message);
    }

    /** Thrown when a purchase references a user that does not exist. */
    public static final class UnknownUser extends PurchaseException {
        public UnknownUser(UserId userId) {
            super("L'identifiant `" + userId + "` ne correspond à aucun utilisateur connu");
        }
    }

    /** Thrown when no purchase matches a given id. */
    public static final class NotFound extends PurchaseException {
        public NotFound(PurchaseId id) {
            super("Achat introuvable : " + id);
        }
    }
}
