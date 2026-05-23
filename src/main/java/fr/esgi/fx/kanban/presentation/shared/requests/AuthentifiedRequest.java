package fr.esgi.fx.kanban.presentation.shared.requests;

import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.Map;

public interface AuthentifiedRequest<C> {
    Map<String, String> validate();

    C toCommand(String authorId);
}
