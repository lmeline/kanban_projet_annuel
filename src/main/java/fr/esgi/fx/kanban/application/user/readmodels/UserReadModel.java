package fr.esgi.fx.kanban.application.user.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.domain.user.User;

public record UserReadModel(
    String id,
    @JsonProperty("username")
    String userName,
    String email

) {
    public static UserReadModel fromUserEntity(User user) {
        return new UserReadModel(
            user.id().toString(),
            user.userName().value(),
            user.email().value()
        );
    }
}
