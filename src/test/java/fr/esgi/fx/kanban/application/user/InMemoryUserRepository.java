package fr.esgi.fx.kanban.application.user;

import fr.esgi.fx.kanban.domain.user.User;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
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
    public User add(User newUser) {
        UserId id = UserId.fromLong(seq.getAndIncrement());
        User persisted = User.restore(
                id,
                newUser.getUserName(),
                newUser.getEmail(),
                newUser.getPassword(),
                newUser.getTimeStamps()
        );
        store.put(id, persisted);
        return persisted;
    }

    @Override
    public Optional<User> findUserByUsername(UserName username) {
        return store.values().stream()
                .filter(u -> u.getUserName().equals(username))
                .findFirst();
    }

    @Override
    public Optional<User> findUserById(UserId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findUserByEmail(Email email) {
        return store.values().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public void save(User user) {
        if (user.getId() == null || !store.containsKey(user.getId())) {
            add(user);
        } else {
            store.put(user.getId(), user);
        }
    }

    @Override
    public void delete(UserId userId) {
        store.remove(userId);
    }
}
