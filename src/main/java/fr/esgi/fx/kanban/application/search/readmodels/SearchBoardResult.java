package fr.esgi.fx.kanban.application.search.readmodels;

import java.util.UUID;

public record SearchBoardResult(
    UUID id,
    String title,
    String color
) {}
