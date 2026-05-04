package fr.esgi.fx.kanban.application.shared.queries;

/**
 * Gère une requête de lecture et retourne une donnée.
 * @param <Q> Type de la requête.
 * @param <R> Type de la réponse (ReadModel ou DTO).
 */
public interface QueryHandler<Q extends Query, R> {
    R handle(Q query);
}
