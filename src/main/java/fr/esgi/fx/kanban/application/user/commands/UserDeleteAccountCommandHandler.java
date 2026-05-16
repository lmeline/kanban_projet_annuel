package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

/**
 * Handles account deletion.
 * Orchestrates the removal of the user aggregate from the system.
 */
public final class UserDeleteAccountCommandHandler implements CommandHandler<UserDeleteAccountCommand> {
    private final UserRepository repository;

    /**
     * Constructs the handler with the necessary repository port.
     * 
     * @param repository The port for user persistence.
     */
    public UserDeleteAccountCommandHandler(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * Processes the account deletion request.
     *
     * @param command The data identifying the account to delete.
     * @throws UserException.NotFound if the user does not exist.
     */
    @Override
    public void handle(UserDeleteAccountCommand command) {
        repository.findUserById(command.userId())
                .orElseThrow(() -> new UserException.NotFound(command.userId()));

        repository.delete(command.userId());
    }
}
