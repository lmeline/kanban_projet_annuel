package fr.esgi.fx.kanban.application.user.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.domain.user.entities.User;

public record UserSummary(
        Long id,
        String email,
        @JsonProperty("username")
        String userName
) {
    public static UserSummary fromUserEntity(User user) {
        return new UserSummary(
                user.getId().value(),
                user.getEmail().value(),
                user.getUserName().value()
        );
    }
}
