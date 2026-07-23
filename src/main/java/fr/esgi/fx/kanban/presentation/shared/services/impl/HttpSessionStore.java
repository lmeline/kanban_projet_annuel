package fr.esgi.fx.kanban.presentation.shared.services.impl;

import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.presentation.shared.services.CsrfTokenService;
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
    private static final String CSRF_TOKEN_KEY   = "csrfToken";

    private final HttpServletRequest request;
    private final CsrfTokenService csrfTokenService;

    public HttpSessionStore(HttpServletRequest request) {
        this(request, new CsrfTokenService());
    }

    public HttpSessionStore(HttpServletRequest request, CsrfTokenService csrfTokenService) {
        this.request = request;
        this.csrfTokenService = csrfTokenService;
    }

    /**
     * Saves the user in the session.
     * Always creates a new session ID to prevent session fixation attacks.
     * A fresh CSRF token is generated for the new session on first access.
     *
     * @param user The user summary to store.
     */
    @Override
    public void save(UserReadModel user) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        request.getSession(true).setAttribute(USER_SESSION_KEY, user);
    }

    /**
     * Updates the stored user without rotating the session id.
     * Preserves session-scoped attributes such as the CSRF token,
     * so a logged-in client doesn't get invalidated by a profile update.
     */
    @Override
    public void refresh(UserReadModel user) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            save(user);
            return;
        }
        session.setAttribute(USER_SESSION_KEY, user);
    }

    /**
     * Retrieves the current user from the session without creating one if it doesn't exist.
     */
    @Override
    public Optional<UserReadModel> current() {
        HttpSession session = request.getSession(false);
        if (session == null) return Optional.empty();
        return Optional.ofNullable((UserReadModel) session.getAttribute(USER_SESSION_KEY));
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

    /**
     * Returns the CSRF token for the current session, generating one on first access.
     * The token lives for the entire session and is invalidated when the session ends.
     */
    @Override
    public String csrfToken() {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(CSRF_TOKEN_KEY);
        if (token == null) {
            token = csrfTokenService.generate();
            session.setAttribute(CSRF_TOKEN_KEY, token);
        }
        return token;
    }

    /**
     * Generates and stores a new CSRF token, replacing the previous one.
     */
    @Override
    public void rotateCsrfToken() {
        request.getSession(true).setAttribute(CSRF_TOKEN_KEY, csrfTokenService.generate());
    }
}
