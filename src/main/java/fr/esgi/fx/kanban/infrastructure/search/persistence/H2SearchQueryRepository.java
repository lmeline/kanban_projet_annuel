package fr.esgi.fx.kanban.infrastructure.search.persistence;

import fr.esgi.fx.kanban.application.search.ports.GlobalSearchQueryRepository;
import fr.esgi.fx.kanban.application.search.readmodels.GlobalSearchResults;
import fr.esgi.fx.kanban.application.search.readmodels.SearchBoardResult;
import fr.esgi.fx.kanban.application.search.readmodels.SearchTaskResult;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.List;
import java.util.UUID;

public class H2SearchQueryRepository extends H2Repository implements GlobalSearchQueryRepository {

    public H2SearchQueryRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public GlobalSearchResults search(String searchTerm) {
        String likePattern = "%" + searchTerm.toLowerCase() + "%";

        List<SearchBoardResult> boards = database.queryMany(
                "SELECT id, title, color FROM boards WHERE LOWER(title) LIKE ?",
                (rs) -> new SearchBoardResult(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("title"),
                        rs.getString("color")
                ),
                likePattern
        );

        List<SearchTaskResult> tasks = database.queryMany(
                "SELECT t.id, t.title, t.content as description, t.board_id, b.title as board_title " +
                        "FROM tasks t " +
                        "JOIN boards b ON t.board_id = b.id " +
                        "WHERE LOWER(t.title) LIKE ? OR LOWER(t.content) LIKE ?",
                (rs) -> new SearchTaskResult(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("title"),
                        rs.getString("description"),
                        UUID.fromString(rs.getString("board_id")),
                        rs.getString("board_title")
                ),
                likePattern, likePattern
        );

        return new GlobalSearchResults(boards, tasks);
    }
}
