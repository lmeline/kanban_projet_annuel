package fr.esgi.fx.kanban.application.shared.commands;

/**
 * Gère une commande produisant un résultat (ex: création avec ID).
 * @param <C> Type de la commande.
 * @param <O> Type du résultat produit.
 */
public interface ResultingCommandHandler<C extends Command, O> {
    O handle(C command);
}
