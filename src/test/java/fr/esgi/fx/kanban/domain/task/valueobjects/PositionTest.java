package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.PositionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void it_should_create_from_double() {
        Position pos = Position.of(1.5);
        assertEquals(1.5, pos.value());
    }

    @Test
    void it_should_throw_on_nan() {
        assertThrows(PositionException.Invalid.class, () -> Position.of(Double.NaN));
    }

    @Test
    void it_should_throw_on_infinite() {
        assertThrows(PositionException.Invalid.class, () -> Position.of(Double.POSITIVE_INFINITY));
        assertThrows(PositionException.Invalid.class, () -> Position.of(Double.NEGATIVE_INFINITY));
    }

    @Test
    void it_should_return_initial_position() {
        Position pos = Position.initial();
        assertEquals(1.0, pos.value());
    }

    @Test
    void between_should_return_initial_when_both_null() {
        Position pos = Position.between(null, null);
        assertEquals(Position.initial(), pos);
    }

    @Test
    void between_should_offset_from_after_when_before_is_null() {
        Position after = Position.of(10.0);
        Position pos = Position.between(null, after);
        assertEquals(9.0, pos.value());
    }

    @Test
    void between_should_offset_from_before_when_after_is_null() {
        Position before = Position.of(10.0);
        Position pos = Position.between(before, null);
        assertEquals(11.0, pos.value());
    }

    @Test
    void between_should_calculate_average() {
        Position before = Position.of(10.0);
        Position after = Position.of(20.0);
        Position pos = Position.between(before, after);
        assertEquals(15.0, pos.value());
    }

    @Test
    void comparison_methods_should_work() {
        Position low = Position.of(1.0);
        Position high = Position.of(2.0);

        assertTrue(low.isBefore(high));
        assertFalse(high.isBefore(low));
        assertTrue(high.isAfter(low));
        assertFalse(low.isAfter(high));
    }
}
