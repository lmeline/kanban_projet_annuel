package fr.esgi.fx.kanban.infrastructure.user.adapters;


import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.PlainPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.RawPassword;
import org.mindrot.jbcrypt.BCrypt;

public class BcryptPasswordHasher implements PasswordHasher {

    @Override
    public HashedPassword hash(RawPassword password) {
        String hashed = BCrypt.hashpw(password.value(), BCrypt.gensalt(12));
        return new HashedPassword(hashed);
    }

    @Override
    public boolean matches(RawPassword raw, HashedPassword hashed) {
        return BCrypt.checkpw(raw.value(), hashed.value());
    }

    @Override
    public boolean matches(PlainPassword plain, HashedPassword hashed) {
        return BCrypt.checkpw(plain.value(), hashed.value());
    }
}
