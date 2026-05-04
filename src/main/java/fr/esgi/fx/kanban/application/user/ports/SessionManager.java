package fr.esgi.fx.kanban.application.user.ports;

import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;

import java.util.Optional;

public interface SessionManager {
    void createSession(UserReadModel user);
    void invalidateSession();
    Optional<UserReadModel> getCurrentUser();
}
