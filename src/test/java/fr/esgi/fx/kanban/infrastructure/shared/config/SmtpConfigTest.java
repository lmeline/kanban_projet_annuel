package fr.esgi.fx.kanban.infrastructure.shared.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SmtpConfig Unit Tests")
class SmtpConfigTest {

    @Test
    @DisplayName("Should load SMTP configurations from classpath properties")
    void shouldLoadFromProperties() {
        SmtpConfig config = SmtpConfig.fromProperties();

        assertNotNull(config);
        assertEquals("smtp.test.com", config.host());
        assertEquals(587, config.port());
        assertEquals("test@test.com", config.from());
        assertEquals("test-user", config.username());
        assertEquals("test-pwd", config.password());
    }

    @Test
    @DisplayName("Should detect authentication requirements correctly")
    void shouldDetectAuthentication() {
        SmtpConfig configWithAuth = new SmtpConfig("host", 465, "from", "user", "pwd");
        SmtpConfig configNoAuthEmpty = new SmtpConfig("host", 465, "from", "", "pwd");
        SmtpConfig configNoAuthNull = new SmtpConfig("host", 465, "from", null, "pwd");

        assertTrue(configWithAuth.hasAuthentication());
        assertFalse(configNoAuthEmpty.hasAuthentication());
        assertFalse(configNoAuthNull.hasAuthentication());
    }
}
