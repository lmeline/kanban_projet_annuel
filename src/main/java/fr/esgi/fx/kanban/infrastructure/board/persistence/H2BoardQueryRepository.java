package fr.esgi.fx.kanban.infrastructure.board.persistence;

import fr.esgi.fx.kanban.application.board.ports.BoardQueryRepository;
import fr.esgi.fx.kanban.application.board.queries.RetrieveUserBoardsQuery;
import fr.esgi.fx.kanban.application.board.readmodels.BoardReadModel;
import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.List;
import java.util.Optional;

public class H2BoardQueryRepository extends H2Repository implements BoardQueryRepository {

    public H2BoardQueryRepository(JdbcTemplate database) {
        super(database);
    }

    @Override
    public Paginator<BoardSummary> retrieveUserBoards(RetrieveUserBoardsQuery query) {

        List<BoardSummary> boards =  database.queryMany(
                """
                        SELECT
                            *
                        FROM
                            list_boards
                        WHERE
                            id IN (SELECT board_id FROM boards_members WHERE user_id = ?)
                        ORDER BY last_activity_at, id DESC LIMIT (?+1) OFFSET ?;
                    """,
                BoardReadModelRowMapper::toSummary,
                query.connectedUser().value(),
                query.pagination().size(),
                query.pagination().size() * (query.pagination().page() - 1)
        );

        boolean hasNext = false;

        if (boards.size() > query.pagination().size()) {
            hasNext = true;
            boards.removeLast();
        }

        return new Paginator<>(boards, hasNext);
    }

    @Override
    public Optional<BoardReadModel> retrieveBoardById(BoardId id) {
        return database.queryOne(
                "SELECT * FROM board_details WHERE id = ?",
                BoardReadModelRowMapper::toReadModel,
                id.value()
        );
    }
}
