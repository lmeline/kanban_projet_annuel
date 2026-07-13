package fr.esgi.fx.kanban.domain.user.valueobjects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HashedPassword Value Object Unit Tests")
class HashedPasswordTest {

    @Test
    @DisplayName("Should create HashedPassword from string")
    void shouldCreateFromString() {
        String pwdStr = "some_hash";
        HashedPassword pwd = HashedPassword.fromString(pwdStr);
        assertEquals(pwdStr, pwd.value());
    }

    @Test
    @DisplayName("Should support equality check")
    void shouldSupportEquality() {
        HashedPassword pwd1 = HashedPassword.fromString("hash");
        HashedPassword pwd2 = HashedPassword.fromString("hash");
        HashedPassword pwd3 = HashedPassword.fromString("different");

        assertEquals(pwd1, pwd2);
        assertNotEquals(pwd1, pwd3);
        assertEquals(pwd1.hashCode(), pwd2.hashCode());
    }
}
