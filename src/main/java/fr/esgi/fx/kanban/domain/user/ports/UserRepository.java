package fr.esgi.fx.kanban.domain.user.ports;

import fr.esgi.fx.kanban.domain.user.entities.User;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.util.Optional;

public interface UserRepository {
    User add(User newUser);

    Optional<User> findUserByUsername(UserName username);
    Optional<User> findUserById(UserId id);
    Optional<User> findUserByEmail(Email email);

    void save(User user);

    void delete(UserId userId);
}
