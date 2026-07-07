package fr.esgi.fx.kanban.infrastructure.shared.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public record SmtpConfig(
        String host,
        int port,
        String from,
        String username,
        String password
) {
    private static final String PROPERTIES_FILE = "/application.properties";

    public boolean hasAuthentication() {
        return username != null && !username.isBlank();
    }

    public static SmtpConfig fromProperties() {
        Properties props = loadProperties();
        return new SmtpConfig(
                props.getProperty("smtp.host", "smtp.gmail.com"),
                Integer.parseInt(props.getProperty("smtp.port", "465")),
                props.getProperty("smtp.from", ""),
                props.getProperty("smtp.username", ""),
                props.getProperty("smtp.password", "")
        );
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = SmtpConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + PROPERTIES_FILE, e);
        }
        return props;
    }
}
