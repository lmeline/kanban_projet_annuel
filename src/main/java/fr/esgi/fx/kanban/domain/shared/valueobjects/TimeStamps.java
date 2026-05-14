package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.TimeStampException;
import java.time.LocalDateTime;

/**
 * Auditing value object for creation and update timestamps.
 * Immutable and ensures updatedAt is never before createdAt.
 *
 * @param createdAt The date and time of creation.
 * @param updatedAt The date and time of the last update.
 */
public record TimeStamps(LocalDateTime createdAt, LocalDateTime updatedAt) {

    /**
     * Validates that the update time is not before the creation time.
     * 
     * @param createdAt Time of creation.
     * @param updatedAt Time of update.
     * @throws TimeStampException.InvalidRange if the range is logically impossible.
     */
    public TimeStamps {
        if (updatedAt.isBefore(createdAt)) {
            throw new TimeStampException.InvalidRange();
        }
    }

    /**
     * Factory method to create initial timestamps (now).
     * 
     * @return A new TimeStamps instance where both dates are 'now'.
     */
    public static TimeStamps create() {
        LocalDateTime now = LocalDateTime.now();
        return new TimeStamps(now, now);
    }

    /**
     * Creates a new instance with the updatedAt field refreshed to 'now'.
     * 
     * @return A new TimeStamps instance.
     */
    public TimeStamps update() {
        return new TimeStamps(this.createdAt, LocalDateTime.now());
    }
}
