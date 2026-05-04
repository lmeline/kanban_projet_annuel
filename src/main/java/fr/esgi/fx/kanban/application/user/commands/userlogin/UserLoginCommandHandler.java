package fr.esgi.fx.kanban.application.user.commands.userlogin;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

public final class UserLoginCommandHandler implements ResultingCommandHandler<UserLoginCommand, UserReadModel> {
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
    public UserReadModel handle(UserLoginCommand command) {

        User user = repository.findUserByUsername(command.username())
                .orElseThrow(() -> new UserException.InvalidPassword());

        if (!passwordHasher.matches(command.password(), user.getPassword())) {
            throw new UserException.InvalidPassword();
        }

        return UserReadModel.fromUserEntity(user);
    }

}
