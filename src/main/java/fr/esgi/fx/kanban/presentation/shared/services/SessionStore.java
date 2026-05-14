package fr.esgi.fx.kanban.presentation.shared.services;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;

import java.util.Optional;

public interface SessionStore {
    void save(UserSummary user);
    Optional<UserSummary> current();
    void invalidate();
}
