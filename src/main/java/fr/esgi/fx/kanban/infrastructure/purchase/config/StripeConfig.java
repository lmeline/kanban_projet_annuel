package fr.esgi.fx.kanban.infrastructure.purchase.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public record StripeConfig(
        String secretKey,
        String webhookSecret,
        String boardPriceId,
        String successUrl,
        String cancelUrl
) {
    private static final String PROPERTIES_FILE = "/application.properties";

    public static StripeConfig fromProperties() {
        Properties props = loadProperties();
        return new StripeConfig(
                props.getProperty("stripe.secret-key", ""),
                props.getProperty("stripe.webhook-secret", ""),
                props.getProperty("stripe.board-price-id", ""),
                props.getProperty("stripe.success-url", "http://localhost:8080/payments/success"),
                props.getProperty("stripe.cancel-url", "http://localhost:8080/payments/cancel")
        );
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = StripeConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + PROPERTIES_FILE, e);
        }
        return props;
    }
}
