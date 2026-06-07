package fr.esgi.fx.kanban.application.search.readmodels;

import java.util.List;

public record GlobalSearchResults(
    List<SearchBoardResult> boards,
    List<SearchTaskResult> tasks
) {}
