package fr.esgi.fx.kanban.infrastructure.shared.config;


import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;
import org.h2.tools.RunScript;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

/**
 * Configuration class for the H2 Database connection.
 * Sets up the HikariCP connection pool and starts the H2 Web Console for debugging.
 * Database location, credentials, and web port are loaded from application.properties.
 */
public class H2DatabaseConfig {
    private static final String PROPERTIES_FILE = "/application.properties";

    /**
     * Schema creation scripts, run in order from the classpath — but only the first time the database
     * is created (see {@link #getPool()}). An existing database is left untouched across restarts;
     * nothing is dropped at boot. Resetting is done by deleting the database files (see README).
     */
    private static final List<String> SCHEMA_SCRIPTS = List.of(
            "/db/01-tables.sql",
            "/db/02-views.sql",
            "/db/03-seeds.sql"
    );

    private static HikariDataSource dataSource;
    private static org.h2.tools.Server webServer;

    /**
     * Initializes (if necessary) and returns the singleton connection pool.
     * Also starts an H2 Web Console on the port defined in application.properties.
     *
     * @return The active DataSource.
     * @throws DatabaseException.ConnectionFailed if the database or web server fails to start.
     */
    public static DataSource getPool() {
        if (dataSource == null) {
            synchronized (H2DatabaseConfig.class) {
                if (dataSource == null) {
                    Properties props = loadProperties();

                    String dbDirectory = props.getProperty("db.directory", "kanban");
                    String dbUsername  = props.getProperty("db.username", "sa");
                    String dbPassword  = props.getProperty("db.password", "");
                    String webPort     = props.getProperty("h2.web.port", "8082");

                    String dbPath = Path.of(System.getProperty("user.home"), dbDirectory).toString();
                    String jdbcUrl = "jdbc:h2:" + dbPath
                            + ";AUTO_SERVER=TRUE;MODE=MySQL;DATABASE_TO_LOWER=TRUE";

                    // The database is initialized only when it does not exist yet. Opening the pool
                    // creates the .mv.db file, so this must be checked before.
                    boolean freshDatabase = !Files.exists(Path.of(dbPath + ".mv.db"));

                    try {
                        webServer = org.h2.tools.Server
                                .createWebServer("-web", "-webPort", webPort)
                                .start();
                        System.out.println("H2 Console : " + webServer.getURL());
                    } catch (SQLException e) {
                        throw new DatabaseException.ConnectionFailed(e);
                    }

                    HikariConfig config = new HikariConfig();
                    config.setDriverClassName("org.h2.Driver");
                    config.setJdbcUrl(jdbcUrl);
                    config.setUsername(dbUsername);
                    config.setPassword(dbPassword);

                    System.out.println("H2 URL : " + jdbcUrl);
                    System.out.println("H2 fichier : " + dbPath + ".mv.db");

                    dataSource = new HikariDataSource(config);

                    // Create tables/views/seeds only for a brand-new database; an existing one is
                    // preserved across restarts. Reset = delete the .mv.db file (see README).
                    if (freshDatabase) {
                        initSchema(dataSource);
                    }
                }
            }
        }
        return dataSource;
    }

    /**
     * Runs the schema scripts in declared order on a single connection from the pool.
     * Each script is executed via H2's {@link RunScript} which natively handles
     * multi-statement files.
     */
    private static void initSchema(DataSource ds) {
        try (Connection conn = ds.getConnection()) {
            for (String script : SCHEMA_SCRIPTS) {
                try (InputStream in = H2DatabaseConfig.class.getResourceAsStream(script)) {
                    if (in == null) {
                        throw new DatabaseException.ConnectionFailed(
                                new IOException("Schema script not found on classpath: " + script));
                    }
                    RunScript.execute(conn, new InputStreamReader(in, StandardCharsets.UTF_8));
                }
            }
        } catch (SQLException | IOException e) {
            throw new DatabaseException.ConnectionFailed(e);
        }
    }

    /**
     * Safely closes the connection pool.
     */
    public static void close() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    /**
     * Loads application.properties from the classpath.
     *
     * @return The loaded properties, or an empty Properties if the file is missing.
     * @throws DatabaseException.ConnectionFailed if the file exists but cannot be read.
     */
    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = H2DatabaseConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new DatabaseException.ConnectionFailed(e);
        }
        return props;
    }
}
