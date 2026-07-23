package fr.esgi.fx.kanban.application.user.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.user.ports.BoardOwnershipChecker;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

/**
 * Handles account deletion.
 * Orchestrates the removal of the user aggregate from the system.
 */
public final class UserDeleteAccountCommandHandler implements CommandHandler<UserDeleteAccountCommand> {
    private final UserRepository repository;
    private final BoardOwnershipChecker boardOwnershipChecker;

    /**
     * @param repository            the port for user persistence.
     * @param boardOwnershipChecker cross-context port telling whether the user still owns a board.
     */
    public UserDeleteAccountCommandHandler(UserRepository repository, BoardOwnershipChecker boardOwnershipChecker) {
        this.repository = repository;
        this.boardOwnershipChecker = boardOwnershipChecker;
    }

    /**
     * Processes the account deletion request.
     *
     * @param command The data identifying the account to delete.
     * @throws UserException.NotFound   if the user does not exist.
     * @throws UserException.OwnsBoards if the user still owns at least one board.
     */
    @Override
    public void handle(UserDeleteAccountCommand command) {
        repository.findById(command.userId())
                .orElseThrow(() -> new UserException.NotFound(command.userId()));

        if (boardOwnershipChecker.ownsAnyBoard(command.userId())) {
            throw new UserException.OwnsBoards(command.userId());
        }

        repository.delete(command.userId());
    }
}
