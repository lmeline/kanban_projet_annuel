package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.Objects;

/**
 * Membership entity inside a {@link Board} aggregate.
 * Associates a {@link UserId} with a {@link BoardRole}.
 * Identity is carried by the underlying user.
 */
public class BoardMember {

    private final UserId id;
    private BoardRole role;

    private BoardMember(UserId id, BoardRole role) {
        this.id = Objects.requireNonNull(id, "id");
        this.role = Objects.requireNonNull(role, "role");
    }

    /**
     * Builds a membership with the provided user and role.
     * Used both for creation and rehydration since members have no transient state.
     *
     * @param id   The user's unique identifier.
     * @param role The role assigned to the user on the board.
     * @return A new BoardMember instance.
     */
    public static BoardMember of(UserId id, BoardRole role) {
        return new BoardMember(id, role);
    }

    /** @return The user's unique identifier. */
    public UserId id() { return this.id; }

    /** @return The current role of the member within the board. */
    public BoardRole role() { return this.role; }

    /**
     * Replaces the current role. The caller (typically the {@link Board} aggregate) is
     * responsible for any business rule around role transitions.
     *
     * @param newRole The new role to assign.
     */
    public void changeRole(BoardRole newRole) {
        this.role = Objects.requireNonNull(newRole, "newRole");
    }

    /** Identity equality: two memberships are equal when their user IDs match. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BoardMember that)) return false;
        return Objects.equals(id, that.id);
    }

    /** @return A hash code based on the user identity. */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
