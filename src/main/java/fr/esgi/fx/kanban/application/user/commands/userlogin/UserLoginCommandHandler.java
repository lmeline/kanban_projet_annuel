package fr.esgi.fx.kanban.application.user.commands.userlogin;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

/**
 * Handles user authentication.
 * Verifies credentials and returns a user summary for the session if successful.
 */
public final class UserLoginCommandHandler implements ResultingCommandHandler<UserLoginCommand, UserSummary> {
    private final PasswordHasher passwordHasher;
    private final UserRepository repository;

    /**
     * Constructs the handler with necessary domain ports.
     * 
     * @param passwordHasher The port for security operations.
     * @param userRepository The port for user persistence.
     */
    public UserLoginCommandHandler(
        PasswordHasher passwordHasher,
        UserRepository userRepository
    ) {
        this.passwordHasher = passwordHasher;
        this.repository = userRepository;
    }

    /**
     * Processes the login request.
     * 
     * @param command The login credentials.
     * @return A UserSummary projection of the authenticated user.
     * @throws UserException.NotFound if no user matches the provided username.
     * @throws UserException.InvalidCredentials if the password does not match.
     */
    @Override
    public UserSummary handle(UserLoginCommand command) {

        User user = repository.findUserByUsername(command.username())
                .orElseThrow(() -> new UserException.NotFound(command.username()));

        if (!passwordHasher.matches(command.password(), user.getPassword())) {
            throw new UserException.InvalidCredentials();
        }

        return UserSummary.fromUserEntity(user);
    }

}
