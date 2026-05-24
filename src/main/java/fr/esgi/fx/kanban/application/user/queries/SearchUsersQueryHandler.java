package fr.esgi.fx.kanban.application.user.queries;

import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;
import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;

import java.util.List;

public final class SearchUsersQueryHandler implements QueryHandler<SearchUsersQuery, List<UserReadModel>> {
    private final UserQueryRepository repository;

    public SearchUsersQueryHandler(UserQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<UserReadModel> handle(SearchUsersQuery query) {
        return repository.searchUsers(query);
    }
}
