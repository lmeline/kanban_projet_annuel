package fr.esgi.fx.kanban.application.shared.commands;

/**
 * Gère une commande sans retour (écriture/modification).
 * @param <C> Type de la commande.
 */
public interface CommandHandler<C extends Command> {

    void handle(C command);
}
