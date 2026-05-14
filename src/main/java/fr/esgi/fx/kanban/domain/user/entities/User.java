package fr.esgi.fx.kanban.domain.user.entities;

import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.domain.user.valueobjects.HashedPassword;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserName;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class User {
    private UserId id;
    private UserName userName;
    private Email email;
    private HashedPassword password;
    private TimeStamps timeStamps;

    public User(
        UserName userName,
        Email email,
        HashedPassword password
    ) {
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.timeStamps = TimeStamps.create();
    }

    public User(
        UserId id,
        UserName userName,
        Email email,
        HashedPassword password,
        TimeStamps timeStamps
    ) {
        this.id = id;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.timeStamps = timeStamps;
    }

    public void updatePassword(HashedPassword newPassword) {
        this.password = newPassword;
    }

    public void updateUserName(UserName userName) {
        this.userName = userName;
        updateTimeStamps();
    }

    public void updateEmail(Email email) {
        this.email = email;
        updateTimeStamps();
    }

    public void updateTimeStamps() {
        timeStamps.update();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(userName, user.userName) && Objects.equals(email, user.email) && Objects.equals(password, user.password) && Objects.equals(timeStamps, user.timeStamps);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userName, email, password, timeStamps);
    }
}
