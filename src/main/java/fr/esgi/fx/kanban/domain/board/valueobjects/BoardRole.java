package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardRoleException;

/**
 * Role of a member within a board, exposed as a hierarchy.
 *
 * <ul>
 *   <li>{@link #MEMBER} — read access plus task-level operations.</li>
 *   <li>{@link #ADMIN}  — full board administration except deletion and role changes.</li>
 *   <li>{@link #OWNER}  — exclusive owner of the board; can delete and transfer ownership.</li>
 * </ul>
 *
 * The {@code level} field carries the explicit hierarchy so the ordering does not
 * depend on declaration order, and so new roles can be inserted at any rank later.
 */
public enum BoardRole {
    MEMBER(1),
    ADMIN(2),
    OWNER(3);

    private final int level;

    BoardRole(int level) {
        this.level = level;
    }

    /**
     * Returns true if {@code this} role grants at least the privileges of {@code other}.
     */
    public boolean isAtLeast(BoardRole other) {
        return this.level >= other.level;
    }

    /**
     * Parses a case-insensitive raw string into a known role.
     *
     * @throws BoardRoleException.NullValue   when the input is null.
     * @throws BoardRoleException.InvalidRole when the input does not match any known role.
     */
    public static BoardRole fromString(String value) {
        if (value == null) {
            throw new BoardRoleException.NullValue();
        }
        try {
            return BoardRole.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new BoardRoleException.InvalidRole(value);
        }
    }
}
