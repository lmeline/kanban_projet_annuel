package fr.esgi.fx.kanban.application.user.queries.retrieveuser;

import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;

public final class RetreiveUserQueryHandler implements QueryHandler<RetreiveUserQuery, UserReadModel> {
    private final UserQueryRepository repository;

    public RetreiveUserQueryHandler(UserQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserReadModel handle(RetreiveUserQuery query) {
        return repository.retreiveUser(query.userId())
                .orElseThrow(() -> new UserException.NotFound(query.userId()));
    }
}
