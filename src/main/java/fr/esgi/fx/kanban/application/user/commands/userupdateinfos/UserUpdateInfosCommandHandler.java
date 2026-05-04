package fr.esgi.fx.kanban.application.user.commands.userupdateinfos;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

public final class UserUpdateInfosCommandHandler implements ResultingCommandHandler<UserUpdateInfosCommand, UserReadModel> {
    private final UserRepository repository;
    private final PasswordHasher hasher;

    public UserUpdateInfosCommandHandler(UserRepository repository, PasswordHasher hasher) {
        this.repository = repository;
        this.hasher = hasher;
    }

    public UserReadModel handle(UserUpdateInfosCommand command) {
        User user = repository.findUserById(command.id())
                .orElseThrow(() -> new UserException.NotFound(command.id()));

        command.password().ifPresent(p -> user.updatePassword(hasher.hash(p)));
        command.email().ifPresent(user::updateEmail);
        command.userName().ifPresent(user::updateUserName);

        repository.save(user);

        return UserReadModel.fromUserEntity(user);
    }
}
