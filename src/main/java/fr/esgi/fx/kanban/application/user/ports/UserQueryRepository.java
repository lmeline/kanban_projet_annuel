package fr.esgi.fx.kanban.application.user.ports;

import fr.esgi.fx.kanban.application.user.queries.SearchUsersQuery;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Port for retrieving optimized user read models (Query side).
 * This repository is read-only and provides projections for the presentation layer.
 */
public interface UserQueryRepository {
    /**
     * Retrieves a detailed read model for a specific user.
     * 
     * @param id The unique identifier of the user.
     * @return An Optional containing the UserReadModel if the user exists.
     */
    Optional<UserReadModel> retrieveUser(UserId id);

    List<UserReadModel> searchUsers(SearchUsersQuery query);
}
