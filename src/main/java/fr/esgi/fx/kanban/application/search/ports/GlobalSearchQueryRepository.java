package fr.esgi.fx.kanban.application.search.ports;

import fr.esgi.fx.kanban.application.search.readmodels.GlobalSearchResults;

public interface GlobalSearchQueryRepository {
    GlobalSearchResults search(String searchTerm);
}
