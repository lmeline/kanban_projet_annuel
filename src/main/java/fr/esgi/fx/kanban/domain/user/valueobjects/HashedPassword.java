package fr.esgi.fx.kanban.domain.user.valueobjects;

public record HashedPassword(String value) {
    public static HashedPassword fromString(String value) {
        return new HashedPassword(value);
    }
}
