package fr.esgi.fx.kanban.infrastructure.shared.config;


import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuration class for the H2 Database connection.
 * Sets up the HikariCP connection pool and starts the H2 Web Console for debugging.
 * Database location, credentials, and web port are loaded from application.properties.
 */
public class H2DatabaseConfig {
    private static final String PROPERTIES_FILE = "/application.properties";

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
                            + ";AUTO_SERVER=TRUE;MODE=MySQL;DATABASE_TO_LOWER=TRUE"
                            + ";INIT=runscript from 'classpath:schema.sql'";

                    try {
                        webServer = org.h2.tools.Server
                                .createWebServer("-web", "-webAllowOthers", "-webPort", webPort)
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
                }
            }
        }
        return dataSource;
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
