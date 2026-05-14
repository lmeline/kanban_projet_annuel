package fr.esgi.fx.kanban.application.user.commands.userupdateinfos;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

/**
 * Handles profile information updates.
 * Orchestrates the update of display name and email address while ensuring uniqueness.
 */
public final class UserUpdateInfosCommandHandler implements ResultingCommandHandler<UserUpdateInfosCommand, UserSummary> {
    private final UserRepository repository;

    /**
     * Constructs the handler with the necessary repository port.
     * 
     * @param repository The port for user persistence.
     */
    public UserUpdateInfosCommandHandler(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * Processes the profile update request.
     * 
     * @param command The data for the profile update.
     * @return A UserSummary projection reflecting the updated state.
     * @throws UserException.NotFound if the user ID is invalid.
     * @throws UserException.UserNameAlreadyTaken if the new username is already in use by another user.
     * @throws UserException.EmailAlreadyTaken if the new email address is already in use by another user.
     */
    @Override
    public UserSummary handle(UserUpdateInfosCommand command) {
        User user = repository.findUserById(command.id())
                .orElseThrow(() -> new UserException.NotFound(command.id()));

        if (!user.getUserName().equals(command.userName())) {
            repository.findUserByUsername(command.userName()).ifPresent(existing -> {
                if (!existing.getId().equals(user.getId())) {
                    throw new UserException.UserNameAlreadyTaken(command.userName());
                }
            });

            user.updateUserName(command.userName());
        }

        if (!user.getEmail().equals(command.email())) {
            repository.findUserByEmail(command.email()).ifPresent(existing -> {
                if (!existing.getId().equals(user.getId())) {
                    throw new UserException.EmailAlreadyTaken(command.email());
                }
            });

            user.updateEmail(command.email());
        }

        repository.save(user);

        return UserSummary.fromUserEntity(user);
    }
}
