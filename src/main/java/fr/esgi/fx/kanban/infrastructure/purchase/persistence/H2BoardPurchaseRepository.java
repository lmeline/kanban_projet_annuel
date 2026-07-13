package fr.esgi.fx.kanban.infrastructure.purchase.persistence;

import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.OutboxWriter;
import fr.esgi.fx.kanban.infrastructure.shared.persistence.H2Repository;

import java.util.Optional;

public final class H2BoardPurchaseRepository extends H2Repository implements BoardPurchaseRepository {

    private final OutboxWriter outboxWriter;

    public H2BoardPurchaseRepository(JdbcTemplate database, OutboxWriter outboxWriter) {
        super(database);
        this.outboxWriter = outboxWriter;
    }

    @Override
    public void insert(BoardPurchase purchase) {
        try {
            database.update(
                    "INSERT INTO board_purchases (id, board_id, user_id, title, color, status) VALUES (?, ?, ?, ?, ?, ?)",
                    purchase.id().value(),
                    purchase.boardId().value(),
                    purchase.userId().value(),
                    purchase.title().value(),
                    purchase.color().value(),
                    purchase.status().name()
            );
        } catch (DatabaseException e) {
            throw new BoardPurchaseRepository.Failure(e);
        }
    }

    @Override
    public Optional<BoardPurchase> findById(PurchaseId id) {
        try {
            return database.queryOne(
                    "SELECT * FROM board_purchases WHERE id = ?",
                    BoardPurchaseRowMapper::toAggregate,
                    id.value()
            );
        } catch (DatabaseException e) {
            throw new BoardPurchaseRepository.Failure(e);
        }
    }

    @Override
    public void save(BoardPurchase purchase) {
        try {
            database.transaction(conn -> {
                database.update(
                        conn,
                        "UPDATE board_purchases SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                        purchase.status().name(),
                        purchase.id().value()
                );
                outboxWriter.write(conn, purchase.pullEvents());
            });
        } catch (DatabaseException e) {
            throw new BoardPurchaseRepository.Failure(e);
        }
    }
}
