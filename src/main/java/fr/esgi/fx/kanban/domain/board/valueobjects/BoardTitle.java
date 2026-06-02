package fr.esgi.fx.kanban.domain.board.valueobjects;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardTitleException;

/**
 * Validated display title of a {@link fr.esgi.fx.kanban.domain.board.Board}.
 * Refuses null, blank and overly long values at construction time.
 */
public record BoardTitle(String value) {

    private static final int LIMIT = 40;

    public BoardTitle {
        if (value != null) {
            value = value.trim();
        }
        if (value == null || value.isBlank()) throw new BoardTitleException.Empty();
        if (value.length() > LIMIT) throw new BoardTitleException.TooLong(LIMIT);
    }

    /**
     * Factory method for callers that hold the raw string (typically from the HTTP layer).
     */
    public static BoardTitle fromString(String value) { return new BoardTitle(value); }
}
