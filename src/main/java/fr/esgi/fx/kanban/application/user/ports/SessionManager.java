package fr.esgi.fx.kanban.application.user.ports;

import fr.esgi.fx.kanban.application.user.readmodels.SessionUser;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.Optional;

public interface SessionManager {
    void createSession(SessionUser user);
    void invalidateSession();
    Optional<SessionUser> getCurrentUser();
}
