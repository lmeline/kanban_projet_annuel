package fr.esgi.fx.kanban.application.shared.readmodels;

import java.util.List;

public record Paginator<T>(
    List<T> items,
    boolean hasNext
){}
