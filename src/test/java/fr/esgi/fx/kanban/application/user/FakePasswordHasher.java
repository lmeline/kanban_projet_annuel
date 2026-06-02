package fr.esgi.fx.kanban.application.user;

import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;

public class FakePasswordHasher implements PasswordHasher {
    @Override
    public HashedPassword hash(RawPassword password) {
        return HashedPassword.fromString("hashed:" + password.value());
    }

    @Override
    public boolean matches(RawPassword raw, HashedPassword hashed) {
        return hashed.value().equals("hashed:" + raw.value());
    }

    @Override
    public boolean matches(PlainPassword plain, HashedPassword hashed) {
        return hashed.value().equals("hashed:" + plain.value());
    }
}
