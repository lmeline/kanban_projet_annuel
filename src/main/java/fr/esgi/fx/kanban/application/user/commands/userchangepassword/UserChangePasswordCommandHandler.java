package fr.esgi.fx.kanban.application.user.commands.userchangepassword;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

public final class UserChangePasswordCommandHandler
        implements CommandHandler<UserChangePasswordCommand> {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserChangePasswordCommandHandler(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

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
