package fr.esgi.fx.kanban.application.board.readmodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.user.User;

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

    /**
     * Builds a read model from the domain entities. Kept available for callers that
     * already hold the {@link BoardMember} and {@link User} aggregates rather than
     * raw JSON from the read repository.
     */
    public static BoardMemberReadModel fromEntity(BoardMember member, User user) {
        return new BoardMemberReadModel(
                member.id().value(),
                user.getUserName().value(),
                user.getEmail().value(),
                member.role().name()
        );
    }
}
