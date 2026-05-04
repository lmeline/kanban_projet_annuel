package fr.esgi.fx.kanban.application.user.commands.userregister;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;

import java.util.Optional;

public final class UserRegisterCommandHandler implements CommandHandler<UserRegisterCommand> {
    UserRepository repository;
    PasswordHasher passwordHasher;

    public UserRegisterCommandHandler(UserRepository repository, PasswordHasher passwordHasher) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
    }

    public void handle(UserRegisterCommand command) {

        Optional<User> existing = repository.findUserByUsername(command.userName());

        if (existing.isPresent()) {
            throw new UserException.EmailAlreadyTaken(command.email());
        }

        HashedPassword passwordHash = passwordHasher.hash(command.password());

        User addedUser = new User(
            command.userName(),
            command.email(),
            passwordHash
        );

        repository.add(addedUser);

    }
}
