package fr.esgi.fx.kanban.application.board.readmodels;

import java.util.List;

/**
 * Projection of a board for listing screens (dashboard).
 * Lightweight on purpose: only the data needed to render a board card.
 */
public record BoardSummary(
        String id,
        String title,
        String color,
        String lastActivityAt,
        int tasksCount,
        List<BoardMemberReadModel> members
) {
    public BoardSummary(String id, String title, String color) {
        this(id, title, color, null, 0, List.of());
    }
}
