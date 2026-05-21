package fr.esgi.fx.kanban.application.board.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Projection of a board member exposing user-facing details (username, email) along
 * with the role within the board. The JSON property aliases match the SQL view shape
 * so Jackson can deserialise the {@code members} JSON array directly.
 */
public record BoardMemberReadModel(
        @JsonProperty("id")
        Long userId,
        @JsonProperty("username")
        String userName,
        String email,
        String role
) {
}
