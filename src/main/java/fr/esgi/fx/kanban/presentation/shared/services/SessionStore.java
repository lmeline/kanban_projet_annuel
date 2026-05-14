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
}
