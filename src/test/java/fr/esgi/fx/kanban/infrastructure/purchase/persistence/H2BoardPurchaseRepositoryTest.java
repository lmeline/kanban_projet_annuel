package fr.esgi.fx.kanban.infrastructure.purchase.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.shared.config.H2DatabaseConfig;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.OutboxWriter;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("H2BoardPurchaseRepository Unit & Integration Tests")
class H2BoardPurchaseRepositoryTest {

    private HikariDataSource dataSource;
    private JdbcTemplate jdbcTemplate;
    private H2BoardPurchaseRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("org.h2.Driver");
        String uniqueDbName = "purchase_repo_test_" + java.util.UUID.randomUUID().toString().replace("-", "");
        config.setJdbcUrl("jdbc:h2:mem:" + uniqueDbName + ";DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        config.setUsername("sa");
        config.setPassword("");
        dataSource = new HikariDataSource(config);

        // Run the schema setup
        try (Connection conn = dataSource.getConnection();
             InputStream in = H2DatabaseConfig.class.getResourceAsStream("/db/01-tables.sql")) {
            assertNotNull(in, "Schema SQL script not found");
            RunScript.execute(conn, new InputStreamReader(in, StandardCharsets.UTF_8));
        }

        jdbcTemplate = new JdbcTemplate(dataSource);
        OutboxWriter outboxWriter = new OutboxWriter(jdbcTemplate, new ObjectMapper());
        repository = new H2BoardPurchaseRepository(jdbcTemplate, outboxWriter);
    }

    @AfterEach
    void tearDown() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    @Test
    @DisplayName("Should insert a purchase and retrieve it correctly with all fields mapped")
    void shouldInsertAndFindPurchase() {
        UserId userId = UserId.generate();
        BoardTitle title = BoardTitle.fromString("Architecture Board");
        Color color = Color.fromString("#FFCC00");
        BoardPurchase purchase = BoardPurchase.start(userId, title, color);

        // Insert
        repository.insert(purchase);

        // Find by Id
        Optional<BoardPurchase> retrievedOpt = repository.findById(purchase.id());
        assertTrue(retrievedOpt.isPresent());

        BoardPurchase retrieved = retrievedOpt.get();
        assertEquals(purchase.id(), retrieved.id());
        assertEquals(purchase.boardId(), retrieved.boardId());
        assertEquals(purchase.userId(), retrieved.userId());
        assertEquals(purchase.title(), retrieved.title());
        assertEquals(purchase.color(), retrieved.color());
        assertEquals(PurchaseStatus.PENDING, retrieved.status());
    }

    @Test
    @DisplayName("Should return Optional.empty() when purchase id is not found")
    void shouldReturnEmptyWhenNotFound() {
        Optional<BoardPurchase> result = repository.findById(PurchaseId.generate());
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should update status and dispatch outbox events when saving purchase")
    void shouldSaveAndUpdatePurchaseStatus() {
        UserId userId = UserId.generate();
        BoardTitle title = BoardTitle.fromString("Delivery Board");
        Color color = Color.fromString("#00AAFF");
        BoardPurchase purchase = BoardPurchase.start(userId, title, color);
        repository.insert(purchase);

        // Confirm the purchase (mutates state + adds domain event)
        purchase.confirm();

        // Save
        repository.save(purchase);

        // Verify status in DB
        BoardPurchase saved = repository.findById(purchase.id()).orElseThrow();
        assertEquals(PurchaseStatus.CONFIRMED, saved.status());

        // Verify that the outbox event was written to outbox_events table
        int outboxCount = jdbcTemplate.queryOne(
                "SELECT COUNT(*) FROM outbox_events",
                rs -> rs.getInt(1)
        ).orElse(0);

        assertEquals(1, outboxCount);
    }

    @Test
    @DisplayName("Should wrap database exception into BoardPurchaseRepository.Failure on insert failure")
    void shouldWrapExceptionOnInsertFailure() {
        UserId userId = UserId.generate();
        BoardPurchase purchase = BoardPurchase.start(userId, BoardTitle.fromString("T"), Color.fromString("#123456"));

        // Drop the table to force a database error
        jdbcTemplate.update("DROP TABLE board_purchases");

        assertThrows(BoardPurchaseRepository.Failure.class, () -> repository.insert(purchase));
    }

    @Test
    @DisplayName("Should wrap database exception into BoardPurchaseRepository.Failure on findById failure")
    void shouldWrapExceptionOnFindByIdFailure() {
        PurchaseId id = PurchaseId.generate();

        // Drop the table to force a database error
        jdbcTemplate.update("DROP TABLE board_purchases");

        assertThrows(BoardPurchaseRepository.Failure.class, () -> repository.findById(id));
    }

    @Test
    @DisplayName("Should wrap database exception into BoardPurchaseRepository.Failure on save failure")
    void shouldWrapExceptionOnSaveFailure() {
        BoardPurchase purchase = BoardPurchase.start(UserId.generate(), BoardTitle.fromString("T"), Color.fromString("#123456"));

        // Drop the table to force a database error
        jdbcTemplate.update("DROP TABLE board_purchases");

        assertThrows(BoardPurchaseRepository.Failure.class, () -> repository.save(purchase));
    }
}
