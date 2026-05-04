package fr.esgi.fx.kanban.domain.shared.valueobjects;

import java.time.LocalDateTime;

public record TimeStamps(LocalDateTime createdAt, LocalDateTime updatedAt) {

    public TimeStamps {
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "updatedAt ne peut pas être antérieur à createdAt"
            );
        }
    }

    public static TimeStamps create() {
        LocalDateTime now = LocalDateTime.now();
        return new TimeStamps(now, now);
    }

    public TimeStamps update() {
        return new TimeStamps(this.createdAt, LocalDateTime.now());
    }
}