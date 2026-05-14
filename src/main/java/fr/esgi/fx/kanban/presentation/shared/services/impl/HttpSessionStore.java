package fr.esgi.fx.kanban.presentation.shared.services.impl;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

/**
 * Implementation of SessionStore using standard Jakarta Servlet HTTP sessions.
 * Provides protection against session fixation and centralizes attribute keys.
 */
public class HttpSessionStore implements SessionStore {
    private static final String USER_SESSION_KEY = "currentUser";
    private final HttpServletRequest request;

    public HttpSessionStore(HttpServletRequest request) {
        this.request = request;
    }

    /**
     * Saves the user in the session.
     * Always creates a new session ID to prevent session fixation attacks.
     * 
     * @param user The user summary to store.
     */
    @Override
    public void save(UserSummary user) {
        // 1. Invalidate old session to change session ID (Security)
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        
        // 2. Create new session and store user
        request.getSession(true).setAttribute(USER_SESSION_KEY, user);
    }

    /**
     * Retrieves the current user from the session without creating one if it doesn't exist.
     */
    @Override
    public Optional<UserSummary> current() {
        HttpSession session = request.getSession(false);
        if (session == null) return Optional.empty();
        return Optional.ofNullable((UserSummary) session.getAttribute(USER_SESSION_KEY));
    }

    /**
     * Invalidates the current session (Logout).
     */
    @Override
    public void invalidate() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
