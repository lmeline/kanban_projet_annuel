package fr.esgi.fx.kanban.application.user.commands.userdeleteaccount;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;

public final class UserDeleteAccountCommandHandler implements CommandHandler<UserDeleteAccountCommand> {
    private final UserRepository repository;

    public UserDeleteAccountCommandHandler(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(UserDeleteAccountCommand command) {
        System.out.println("handler");
        try {
            repository.delete(command.userId());
        } catch (Exception e) {
            e.printStackTrace();
            throw new UserException.NotFound(command.userId());
        }
    }
}
