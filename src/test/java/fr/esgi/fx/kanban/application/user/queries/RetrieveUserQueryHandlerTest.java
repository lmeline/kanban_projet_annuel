package fr.esgi.fx.kanban.application.user.queries;

import fr.esgi.fx.kanban.application.user.InMemoryUserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RetrieveUserQueryHandlerTest {

    private InMemoryUserQueryRepository repository;
    private RetrieveUserQueryHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserQueryRepository();
        handler = new RetrieveUserQueryHandler(repository);
    }

    @Test
    @DisplayName("Should return UserReadModel when user exists")
    void shouldRetrieveUser() {
        UserId id = UserId.fromLong(1L);
        repository.add(id, "john@doe.com", "johndoe");

        UserReadModel model = handler.handle(new RetrieveUserQuery(id));

        assertNotNull(model);
        assertEquals("johndoe", model.userName());
        assertEquals("john@doe.com", model.email());
    }

    @Test
    @DisplayName("Should throw NotFound when user does not exist")
    void shouldThrowNotFound() {
        UserId id = UserId.fromLong(999L);
        assertThrows(UserException.NotFound.class, () -> handler.handle(new RetrieveUserQuery(id)));
    }
}
