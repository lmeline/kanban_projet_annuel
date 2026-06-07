package fr.esgi.fx.kanban.application.search.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;

public record GlobalSearchQuery(String searchTerm) implements Query {}
