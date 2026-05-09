package fr.esgi.fx.kanban.application.user.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.domain.user.entities.User;

public record UserReadModel(
    Long id,
    @JsonProperty("username")
    String userName,
    String email,
    @JsonProperty("created_at")
    String createdAt,
    @JsonProperty("last_modified_at")
    String lastModifiedAt

) {
    public static UserReadModel fromUserEntity(User user) {
        return new UserReadModel(
            user.getId().value(),
            user.getUserName().value(),
            user.getEmail().value(),
            user.getTimeStamps().createdAt().toString(),
            user.getTimeStamps().updatedAt().toString()
        );
    }
}
