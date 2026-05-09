package fr.esgi.fx.kanban.application.user.commands.userlogin;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.SessionUser;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public final class UserLoginCommandHandler implements ResultingCommandHandler<UserLoginCommand, SessionUser> {
    PasswordHasher passwordHasher;
    UserRepository repository;

    public UserLoginCommandHandler(
        PasswordHasher passwordHasher,
        UserRepository userRepository
    ) {
        this.passwordHasher = passwordHasher;
        this.repository = userRepository;
    }

    @Override
    public SessionUser handle(UserLoginCommand command) {

        User user = repository.findUserByUsername(command.username())
                .orElseThrow(() -> new UserException.NotFound(command.username()));

        if (!passwordHasher.matches(command.password(), user.getPassword())) {
            throw new UserException.InvalidCredentials();
        }

        return SessionUser.fromUserEntity(user);
    }

}
