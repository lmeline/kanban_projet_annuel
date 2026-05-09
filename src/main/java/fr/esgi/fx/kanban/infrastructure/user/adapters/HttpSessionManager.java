package fr.esgi.fx.kanban.infrastructure.user.adapters;

import fr.esgi.fx.kanban.application.user.ports.SessionManager;
import fr.esgi.fx.kanban.application.user.readmodels.SessionUser;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

public class HttpSessionManager implements SessionManager {
    private final HttpSession session;

    public HttpSessionManager(HttpSession session) {
        this.session = session;
    }

    @Override
    public void createSession(SessionUser user) {
        session.setAttribute("currentUser", user);
        session.setMaxInactiveInterval(30 * 60);
    }

    @Override
    public void invalidateSession() {
        if (session != null) session.invalidate();
    }

    @Override
    public Optional<SessionUser> getCurrentUser() {
        if (session == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(
                (SessionUser) session.getAttribute("currentUser")
        );
    }
}
