package fr.esgi.fx.kanban.application.search.readmodels;

import java.util.UUID;

public record SearchTaskResult(
    UUID id,
    String title,
    String snippet,
    UUID boardId,
    String boardTitle
) {}
