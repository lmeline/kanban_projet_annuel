package fr.esgi.fx.kanban.presentation.shared.services;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import java.util.Optional;

/**
 * Interface for managing user session state.
 * Abstracts the underlying storage mechanism (HTTP Session, Token, etc.).
 */
public interface SessionStore {
    /**
     * Persists the user's session data.
     *
     * @param user The user projection to store.
     */
    void save(UserSummary user);

    /**
     * Retrieves the currently logged-in user from the session.
     *
     * @return An Optional containing the UserSummary if a session exists.
     */
    Optional<UserSummary> current();

    /**
     * Destroys the current session.
     */
    void invalidate();

    /**
     * Returns the current CSRF token, generating one lazily if none exists.
     * The token is tied to the current session.
     *
     * @return The active CSRF token.
     */
    String csrfToken();

    /**
     * Forces the generation of a new CSRF token for the current session.
     * Useful after privilege changes that don't already rotate the session id.
     */
    void rotateCsrfToken();
}
