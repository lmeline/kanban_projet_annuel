package fr.esgi.fx.kanban.domain.purchase.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.utils.Identifiers;

import java.util.UUID;

/**
 * Strongly typed identifier of a {@link fr.esgi.fx.kanban.domain.purchase.BoardPurchase}.
 */
public record PurchaseId(UUID value) {
    public PurchaseId {
        if (value == null) throw new IdentifierException.NullValue();
    }
    public static PurchaseId fromUuid(UUID value) { return new PurchaseId(value); }
    public static PurchaseId fromString(String value) { return new PurchaseId(Identifiers.parseString(value)); }
    public static PurchaseId generate() { return new PurchaseId(Identifiers.generate()); }
    @Override
    public String toString() { return value.toString(); }
}
