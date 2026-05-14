package fr.esgi.fx.kanban.application.user.commands.userchangepassword;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

/**
 * Handles password change requests.
 * Orchestrates the validation of the current password and the update to the new one.
 */
public final class UserChangePasswordCommandHandler
        implements CommandHandler<UserChangePasswordCommand> {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    /**
     * Constructs the handler with necessary domain ports.
     * 
     * @param userRepository The port for user persistence.
     * @param passwordHasher The port for security operations.
     */
    public UserChangePasswordCommandHandler(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Processes the password change request.
     * 
     * @param command The data for the password change.
     * @throws UserException.NotFound if the user ID is invalid.
     * @throws UserException.InvalidCredentials if the current password is incorrect.
     * @throws UserException.IdenticalPassword if the new password is the same as the old one.
     */
    @Override
    public void handle(UserChangePasswordCommand command) {
        User user = userRepository.findUserById(command.userId())
                .orElseThrow(()-> new UserException.NotFound(command.userId()));

        if (!passwordHasher.matches(command.currentPassword(), user.getPassword())) {
            throw new UserException.InvalidCredentials();
        }

        if (passwordHasher.matches(command.newPassword(), user.getPassword())) {
            throw new UserException.IdenticalPassword();
        }

        user.updatePassword(passwordHasher.hash(command.newPassword()));

        userRepository.save(user);
    }
}
