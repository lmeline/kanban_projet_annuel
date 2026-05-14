package fr.esgi.fx.kanban.domain.user.valueobjects;

public record UserId(Long value) {
    public static UserId fromLong(Long value) {
        return new UserId(value);
    }
}
