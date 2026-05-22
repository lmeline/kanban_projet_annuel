package fr.esgi.fx.kanban.application.board.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Projection of a board member exposing user-facing details (username, email) along
 * with the role within the board. The JSON property aliases match the SQL view shape
 * so Jackson can deserialise the {@code members} JSON array directly.
 *
 * <p>{@code colorBucket} is a derived 0..7 integer used by the UI to assign a stable
 * avatar color class per user. Computed from the userId so the same user always gets
 * the same color across boards.</p>
 */
public record BoardMemberReadModel(
        @JsonProperty("id")
        String userId,
        @JsonProperty("username")
        String userName,
        String email,
        String role,
        int colorBucket
) {
    public BoardMemberReadModel(String userId, String userName, String email, String role) {
        this(userId, userName, email, role, Math.floorMod(userId == null ? 0 : userId.hashCode(), 8));
    }
}
