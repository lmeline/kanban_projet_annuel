package fr.esgi.fx.kanban.infrastructure.purchase.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StripeConfig Unit Tests")
class StripeConfigTest {

    @Test
    @DisplayName("Should load stripe properties correctly from test resources")
    void shouldLoadStripeProperties() {
        StripeConfig config = StripeConfig.fromProperties();

        assertNotNull(config);
        assertEquals("sk_test_12345", config.secretKey());
        assertEquals("whsec_12345", config.webhookSecret());
        assertEquals("price_12345", config.boardPriceId());
        assertEquals("http://localhost:8080/payments/success", config.successUrl());
        assertEquals("http://localhost:8080/payments/cancel", config.cancelUrl());
    }
}
