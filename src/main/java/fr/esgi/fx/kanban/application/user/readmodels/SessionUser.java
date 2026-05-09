package fr.esgi.fx.kanban.application.user.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.domain.user.entities.User;

public record SessionUser(
        Long id,
        String email,
        @JsonProperty("username")
        String userName
) {
    public static SessionUser fromUserEntity(User user) {
        return new SessionUser(
                user.getId().value(),
                user.getEmail().value(),
                user.getUserName().value()
        );
    }
}
