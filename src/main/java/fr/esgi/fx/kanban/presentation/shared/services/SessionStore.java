package fr.esgi.fx.kanban.presentation.shared.services;

import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;

import java.util.Optional;

/**
 * Interface for managing user session state.
 * Abstracts the underlying storage mechanism (HTTP Session, Token, etc.).
 */
public interface SessionStore {
    /**
     * Starts a new authenticated session for the given user.
     * Implementations should rotate the session id to prevent session fixation.
     *
     * @param user The user projection to store.
     */
    void save(UserReadModel user);

    /**
     * Updates the user data of an already authenticated session in place,
     * without rotating the session id or any session-scoped tokens (e.g. CSRF).
     * Falls back to {@link #save(UserReadModel)} if no session exists yet.
     *
     * @param user The updated user projection.
     */
    void refresh(UserReadModel user);

    /**
     * Retrieves the currently logged-in user from the session.
     *
     * @return An Optional containing the UserSummary if a session exists.
     */
    Optional<UserReadModel> current();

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
