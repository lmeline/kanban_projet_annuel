package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.TimeStampException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TimeStampsTest {

    @Test
    @DisplayName("create() should initialize createdAt and updatedAt to the same value")
    void shouldInitializeSameValues() {
        TimeStamps ts = TimeStamps.create();
        assertEquals(ts.createdAt(), ts.updatedAt());
    }

    @Test
    @DisplayName("Should throw InvalidRange if updatedAt is before createdAt")
    void shouldThrowInvalidRange() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime past = now.minusDays(1);
        assertThrows(TimeStampException.InvalidRange.class, () -> new TimeStamps(now, past));
    }

    @Test
    @DisplayName("update() should return a new instance with updatedAt refreshed")
    void shouldRefreshUpdatedAt() throws InterruptedException {
        TimeStamps ts1 = TimeStamps.create();
        LocalDateTime oldUpdated = ts1.updatedAt();
        
        // Wait a bit to ensure time changes
        Thread.sleep(10);
        
        TimeStamps ts2 = ts1.update();
        
        assertNotSame(ts1, ts2);
        assertEquals(ts1.createdAt(), ts2.createdAt());
        assertTrue(ts2.updatedAt().isAfter(oldUpdated));
    }
}
