package fr.esgi.fx.kanban.application.user;

import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UserId, User> store = new HashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    @Override
    public void add(User newUser) {
        store.put(newUser.id(), newUser);
    }


    @Override
    public Optional<User> findByUsername(UserName username) {
        return store.values().stream()
                .filter(u -> u.userName().equals(username))
                .findFirst();
    }

    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return store.values().stream()
                .filter(u -> u.email().equals(email))
                .findFirst();
    }

    @Override
    public void save(User user) {
        if (user.id() == null || !store.containsKey(user.id())) {
            add(user);
        } else {
            store.put(user.id(), user);
        }
    }

    @Override
    public void delete(UserId userId) {
        store.remove(userId);
    }
}
