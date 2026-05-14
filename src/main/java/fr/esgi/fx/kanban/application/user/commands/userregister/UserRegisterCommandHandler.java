package fr.esgi.fx.kanban.application.user.commands.userregister;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;

/**
 * Command handler responsible for the registration of new users.
 * Orchestrates uniqueness checks, password hashing, and user persistence.
 */
public final class UserRegisterCommandHandler implements CommandHandler<UserRegisterCommand> {
    private final UserRepository repository;
    private final PasswordHasher passwordHasher;

    /**
     * Constructs the handler with necessary domain ports.
     * 
     * @param repository     The port for user persistence.
     * @param passwordHasher The port for security operations.
     */
    public UserRegisterCommandHandler(UserRepository repository, PasswordHasher passwordHasher) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Handles the user registration process.
     * 
     * @param command The registration data.
     * @throws UserException.UserNameAlreadyTaken if the username is already in use.
     * @throws UserException.EmailAlreadyTaken if the email address is already in use.
     */
    @Override
    public void handle(UserRegisterCommand command) {
        repository.findUserByUsername(command.userName())
            .ifPresent(_ -> {
                throw new UserException.UserNameAlreadyTaken(command.userName());
            });

        repository.findUserByEmail(command.email())
            .ifPresent(_ -> {
                throw new UserException.EmailAlreadyTaken(command.email());
            });

        HashedPassword passwordHash = passwordHasher.hash(command.password());

        User addedUser = User.create(
            command.userName(),
            command.email(),
            passwordHash
        );

        repository.add(addedUser);
    }
}
