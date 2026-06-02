package fr.esgi.fx.kanban.application.user;

import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.queries.SearchUsersQuery;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserQueryRepository implements UserQueryRepository {
    private final Map<UserId, UserReadModel> store = new HashMap<>();

    public void add(UserId id, String email, String userName) {
        store.put(id, new UserReadModel(id.toString(), userName, email));
    }

    @Override
    public Optional<UserReadModel> retrieveUser(UserId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<UserReadModel> searchUsers(SearchUsersQuery query) {
        return List.of();
    }
}
