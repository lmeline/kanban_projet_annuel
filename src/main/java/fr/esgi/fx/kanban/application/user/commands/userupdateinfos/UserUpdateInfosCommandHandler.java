package fr.esgi.fx.kanban.application.user.commands.userupdateinfos;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

public final class UserUpdateInfosCommandHandler implements ResultingCommandHandler<UserUpdateInfosCommand, UserSummary> {
    private final UserRepository repository;

    public UserUpdateInfosCommandHandler(UserRepository repository) {
        this.repository = repository;
    }

    public UserSummary handle(UserUpdateInfosCommand command) {
        User user = repository.findUserById(command.id())
                .orElseThrow(() -> new UserException.NotFound(command.id()));
        System.out.println(command.userName().value());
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
