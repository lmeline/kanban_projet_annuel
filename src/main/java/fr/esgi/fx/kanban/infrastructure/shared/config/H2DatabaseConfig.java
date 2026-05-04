package fr.esgi.fx.kanban.infrastructure.shared.config;


import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.esgi.fx.kanban.infrastructure.shared.exceptions.DatabaseException;

import javax.sql.DataSource;
import java.sql.SQLException;

public class H2DatabaseConfig {
    private static HikariDataSource dataSource;
    private static org.h2.tools.Server webServer;

    public static DataSource getPool() {
        if (dataSource == null) {
            synchronized (H2DatabaseConfig.class) {
                if (dataSource == null) {
                    try {
                        webServer = org.h2.tools.Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
                        System.out.println("H2 Console : " + webServer.getURL());
                    } catch (SQLException e) {
                        throw new DatabaseException.ConnectionFailed(e);
                    }

                    HikariConfig config = new HikariConfig();
                    config.setDriverClassName("org.h2.Driver");
                    config.setJdbcUrl("jdbc:h2:/Users/nico/kanban;AUTO_SERVER=TRUE;MODE=MySQL;DATABASE_TO_LOWER=TRUE;INIT=runscript from 'classpath:schema.sql'");
                    config.setUsername("sa");
                    config.setPassword("");

                    System.out.println("H2 URL : " + config.getJdbcUrl());
                    System.out.println("H2 fichier : " + System.getProperty("user.home") + "/kanban.mv.db");

                    dataSource = new HikariDataSource(config);
                }
            }
        }
        return dataSource;
    }

    public static void close() {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
