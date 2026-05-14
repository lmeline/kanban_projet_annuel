package fr.esgi.fx.kanban.application.user.queries.retrieveuser;

import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;

/**
 * Query handler responsible for retrieving user read models for display.
 * Isolates the presentation layer from the domain aggregate.
 */
public final class RetrieveUserQueryHandler implements QueryHandler<RetrieveUserQuery, UserReadModel> {
    private final UserQueryRepository repository;

    /**
     * Constructs the handler with the query-specific repository.
     * 
     * @param repository The port for optimized user retrieval.
     */
    public RetrieveUserQueryHandler(UserQueryRepository repository) {
        this.repository = repository;
    }

    /**
     * Executes the query to find a user by their ID and return a projection.
     *
     * @param query The retrieval criteria containing the user ID.
     * @return The UserReadModel if found.
     * @throws UserException.NotFound if the user does not exist.
     */
    @Override
    public UserReadModel handle(RetrieveUserQuery query) {
        return repository.retrieveUser(query.userId())
                .orElseThrow(() -> new UserException.NotFound(query.userId()));
    }
}
