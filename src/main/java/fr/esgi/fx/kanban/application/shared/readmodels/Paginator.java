package fr.esgi.fx.kanban.application.shared.readmodels;

import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;

import java.util.List;

public record Paginator<T>(
    List<T> items,
    boolean hasNext
){
    public Paginator(List<BoardSummary> paginated, int start, int end, int size) {
        this((List<T>) paginated, end < size);
    }
}
