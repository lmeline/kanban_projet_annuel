package fr.esgi.fx.kanban.domain.user.ports;

import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;

public interface PasswordHasher {
    HashedPassword hash(RawPassword password);
    boolean matches(RawPassword raw, HashedPassword hashed);
    boolean matches(PlainPassword plain, HashedPassword hashed);
}
