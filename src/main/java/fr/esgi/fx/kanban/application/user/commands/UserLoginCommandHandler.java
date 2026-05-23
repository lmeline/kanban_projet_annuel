package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

/**
 * Handles user authentication.
 * Verifies credentials and returns a user summary for the session if successful.
 */
public final class UserLoginCommandHandler implements ResultingCommandHandler<UserLoginCommand, UserReadModel> {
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
    public UserReadModel handle(UserLoginCommand command) {

        User user = repository.findByUsername(command.username())
                .orElseThrow(() -> new UserException.NotFound(command.username()));

        if (!passwordHasher.matches(command.password(), user.password())) {
            throw new UserException.InvalidCredentials();
        }

        return UserReadModel.fromUserEntity(user);
    }

}
