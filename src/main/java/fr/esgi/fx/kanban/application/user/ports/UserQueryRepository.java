package fr.esgi.fx.kanban.application.user.ports;

import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.List;
import java.util.Optional;

public interface UserQueryRepository {
    Optional<UserReadModel> retreiveUser(UserId id);
}
