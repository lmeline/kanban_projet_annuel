package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardTitleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BoardTitle Value Object Unit Tests")
class BoardTitleTest {

    @Test
    @DisplayName("Should create BoardTitle with valid text")
    void shouldCreateValidBoardTitle() {
        BoardTitle title = BoardTitle.fromString("My Project Board");
        assertEquals("My Project Board", title.value());
    }

    @Test
    @DisplayName("Should throw Empty when null title")
    void shouldThrowEmptyForNullTitle() {
        assertThrows(BoardTitleException.Empty.class, () -> BoardTitle.fromString(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\n"})
    @DisplayName("Should throw Empty when blank title")
    void shouldThrowEmptyForBlankTitle(String blankTitle) {
        assertThrows(BoardTitleException.Empty.class, () -> BoardTitle.fromString(blankTitle));
    }

    @Test
    @DisplayName("Should throw TooLong when title exceeds 40 characters")
    void shouldThrowTooLongWhenExceeds40() {
        String longTitle = "a".repeat(41);
        assertThrows(BoardTitleException.TooLong.class, () -> BoardTitle.fromString(longTitle));
    }

    @Test
    @DisplayName("Should accept title with exactly 40 characters")
    void shouldAccept40CharacterTitle() {
        String title40 = "a".repeat(40);
        BoardTitle boardTitle = BoardTitle.fromString(title40);
        assertEquals(title40, boardTitle.value());
    }

    @Test
    @DisplayName("Should strip whitespace from title")
    void shouldStripWhitespace() {
        BoardTitle title = BoardTitle.fromString("  My Board  ");
        assertEquals("My Board", title.value());
    }

    @Test
    @DisplayName("Should accept special characters in title")
    void shouldAcceptSpecialCharacters() {
        BoardTitle title = BoardTitle.fromString("Project 2024 - V1.0!");
        assertEquals("Project 2024 - V1.0!", title.value());
    }
}