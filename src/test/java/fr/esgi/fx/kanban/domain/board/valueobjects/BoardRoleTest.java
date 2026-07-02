package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardRoleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BoardRole Value Object Unit Tests")
class BoardRoleTest {

    @Test
    @DisplayName("Should parse 'MEMBER' role from string")
    void shouldParseMemberRole() {
        BoardRole role = BoardRole.fromString("MEMBER");
        assertEquals(BoardRole.MEMBER, role);
    }

    @Test
    @DisplayName("Should parse 'ADMIN' role from string")
    void shouldParseAdminRole() {
        BoardRole role = BoardRole.fromString("ADMIN");
        assertEquals(BoardRole.ADMIN, role);
    }

    @Test
    @DisplayName("Should parse 'OWNER' role from string")
    void shouldParseOwnerRole() {
        BoardRole role = BoardRole.fromString("OWNER");
        assertEquals(BoardRole.OWNER, role);
    }

    @Test
    @DisplayName("Should parse role case-insensitively")
    void shouldParseCaseInsensitive() {
        assertEquals(BoardRole.MEMBER, BoardRole.fromString("member"));
        assertEquals(BoardRole.ADMIN, BoardRole.fromString("admin"));
        assertEquals(BoardRole.OWNER, BoardRole.fromString("owner"));
    }

    @Test
    @DisplayName("Should parse role with leading/trailing whitespace")
    void shouldParseWithWhitespace() {
        BoardRole role = BoardRole.fromString("  MEMBER  ");
        assertEquals(BoardRole.MEMBER, role);
    }

    @Test
    @DisplayName("Should throw InvalidRole for unknown role")
    void shouldThrowInvalidRoleForUnknown() {
        assertThrows(BoardRoleException.InvalidRole.class, () -> BoardRole.fromString("SUPERADMIN"));
    }

    @Test
    @DisplayName("Should throw NullValue when null string provided")
    void shouldThrowNullValueForNullString() {
        assertThrows(BoardRoleException.NullValue.class, () -> BoardRole.fromString(null));
    }

    @Test
    @DisplayName("Should return true for isAtLeast with equal role")
    void shouldReturnTrueForEqualRole() {
        assertTrue(BoardRole.MEMBER.isAtLeast(BoardRole.MEMBER));
        assertTrue(BoardRole.ADMIN.isAtLeast(BoardRole.ADMIN));
        assertTrue(BoardRole.OWNER.isAtLeast(BoardRole.OWNER));
    }

    @Test
    @DisplayName("Should return true for isAtLeast with lower role")
    void shouldReturnTrueForHigherRole() {
        assertTrue(BoardRole.ADMIN.isAtLeast(BoardRole.MEMBER));
        assertTrue(BoardRole.OWNER.isAtLeast(BoardRole.MEMBER));
        assertTrue(BoardRole.OWNER.isAtLeast(BoardRole.ADMIN));
    }

    @Test
    @DisplayName("Should return false for isAtLeast with higher role")
    void shouldReturnFalseForLowerRole() {
        assertFalse(BoardRole.MEMBER.isAtLeast(BoardRole.ADMIN));
        assertFalse(BoardRole.MEMBER.isAtLeast(BoardRole.OWNER));
        assertFalse(BoardRole.ADMIN.isAtLeast(BoardRole.OWNER));
    }
}