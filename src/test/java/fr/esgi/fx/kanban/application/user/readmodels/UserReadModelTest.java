package fr.esgi.fx.kanban.application.user.readmodels;

import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserReadModel Unit Tests")
class UserReadModelTest {

    @Test
    @DisplayName("Should instantiate and access UserReadModel correctly")
    void testUserReadModel() {
        UserReadModel readModel = new UserReadModel("user-1", "Alice", "alice@example.com");
        assertEquals("user-1", readModel.id());
        assertEquals("Alice", readModel.userName());
        assertEquals("alice@example.com", readModel.email());

        UserReadModel copy = new UserReadModel("user-1", "Alice", "alice@example.com");
        assertEquals(readModel, copy);
        assertEquals(readModel.hashCode(), copy.hashCode());
        assertNotNull(readModel.toString());
    }

    @Test
    @DisplayName("Should map from User entity correctly")
    void testFromUserEntity() {
        UUID uuid = UUID.randomUUID();
        UserId userId = UserId.fromUuid(uuid);
        UserName userName = UserName.fromString("Alice");
        Email email = Email.fromString("alice@example.com");
        HashedPassword password = HashedPassword.fromString("hashed_pwd");

        User user = User.restore(userId, userName, email, password);

        UserReadModel readModel = UserReadModel.fromUserEntity(user);

        assertEquals(uuid.toString(), readModel.id());
        assertEquals("Alice", readModel.userName());
        assertEquals("alice@example.com", readModel.email());
    }
}
