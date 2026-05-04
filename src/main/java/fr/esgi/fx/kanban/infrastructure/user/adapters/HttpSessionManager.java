package fr.esgi.fx.kanban.infrastructure.user.adapters;

import fr.esgi.fx.kanban.application.user.ports.SessionManager;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

public class HttpSessionManager implements SessionManager {
    private final HttpSession session;

    public HttpSessionManager(HttpSession session) {
        this.session = session;
    }

    @Override
    public void createSession(UserReadModel user) {
        session.setAttribute("currentUser", user);
        session.setMaxInactiveInterval(30 * 60);
    }

    @Override
    public void invalidateSession() {
        session.invalidate();
    }

    @Override
    public Optional<UserReadModel> getCurrentUser() {
        if (session == null) {
            return Optional.empty(); // ← pas de session = pas connecté
        }
        return Optional.ofNullable(
                (UserReadModel) session.getAttribute("currentUser")
        );
    }
}
