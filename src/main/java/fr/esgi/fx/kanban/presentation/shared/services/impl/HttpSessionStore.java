package fr.esgi.fx.kanban.presentation.shared.services.impl;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

public class HttpSessionStore implements SessionStore {
    private final HttpServletRequest request;

    public HttpSessionStore(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void save(UserSummary user) {
        request.getSession(true).setAttribute("currentUser", user);
    }

    @Override
    public Optional<UserSummary> current() {
        HttpSession session = request.getSession(false);
        if (session == null) return Optional.empty();
        return Optional.ofNullable((UserSummary) session.getAttribute("currentUser"));
    }

    @Override
    public void invalidate() {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }
}
