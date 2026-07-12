package fr.esgi.fx.kanban.application.user.queries;

import fr.esgi.fx.kanban.application.shared.queries.parameters.Research;
import fr.esgi.fx.kanban.application.user.ports.UserQueryRepository;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SearchUsersQueryHandler Unit Tests")
class SearchUsersQueryHandlerTest {

    @Test
    @DisplayName("Should return matching users from repository search")
    void shouldReturnSearchedUsers() {
        // Arrange
        UserReadModel user1 = new UserReadModel("user-id-1", "john.doe", "john@doe.com");
        UserReadModel user2 = new UserReadModel("user-id-2", "jane.doe", "jane@doe.com");
        List<UserReadModel> expectedResults = List.of(user1, user2);

        SearchUsersQuery query = new SearchUsersQuery(
                Research.fromString("doe"),
                Optional.of(BoardId.generate())
        );

        UserQueryRepository repositoryStub = new UserQueryRepository() {
            @Override
            public Optional<UserReadModel> retrieveUser(fr.esgi.fx.kanban.domain.user.valueobjects.UserId id) {
                return Optional.empty();
            }

            @Override
            public List<UserReadModel> searchUsers(SearchUsersQuery q) {
                assertEquals(query, q);
                return expectedResults;
            }
        };

        SearchUsersQueryHandler handler = new SearchUsersQueryHandler(repositoryStub);

        // Act
        List<UserReadModel> result = handler.handle(query);

        // Assert
        assertEquals(expectedResults, result);
        assertEquals(2, result.size());
    }
}
