package fr.esgi.fx.kanban.infrastructure.shared.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * SMTP configuration for the outgoing mail server, loaded from
 * {@code application.properties}. Holds the connection target and the
 * credentials used to authenticate against the provider.
 *
 * @param host     SMTP server host.
 * @param port     SMTP server port (SSL).
 * @param from     sender address.
 * @param username authentication username (full email address).
 * @param password authentication password (provider App Password).
 */
public record SmtpConfig(
        String host,
        int port,
        String from,
        String username,
        String password
) {
    private static final String PROPERTIES_FILE = "/application.properties";

    /** Whether a username is set and authentication should be attempted. */
    public boolean hasAuthentication() {
        return username != null && !username.isBlank();
    }

    /**
     * Loads the SMTP configuration from {@code application.properties} on the
     * classpath, falling back to defaults when a key is absent.
     *
     * @return the SMTP configuration.
     */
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
