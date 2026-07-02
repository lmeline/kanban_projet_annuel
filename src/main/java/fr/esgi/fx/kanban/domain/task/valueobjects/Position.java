package fr.esgi.fx.kanban.domain.task.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.PositionException;

/**
 * Fractional position of a {@link fr.esgi.fx.kanban.domain.task.Task} inside its column.
 *
 * <p>Backed by a {@code double} to support fractional indexing: inserting a task between
 * two existing positions only computes the average — no global shift of subsequent rows.
 * The trade-off is the eventual loss of precision after many consecutive inserts at the
 * same spot, mitigated by a periodic rebalance handled at the infrastructure layer.</p>
 */
public record Position(double value) {

    private static final double DEFAULT_GAP = 1.0;

    public Position {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new PositionException.Invalid();
        }
    }

    public static Position of(double value) { return new Position(value); }

    /** The very first position used when a column has no task yet. */
    public static Position initial() { return new Position(DEFAULT_GAP); }

    /**
     * Computes a position strictly between {@code before} and {@code after}.
     * A {@code null} bound means "no neighbour on that side": the result is then
     * offset by {@link #DEFAULT_GAP} from the existing bound, or {@link #initial()}
     * if both are {@code null}.
     */
    public static Position between(Position before, Position after) {
        if (before == null && after == null) return initial();
        if (before == null) return new Position(after.value - DEFAULT_GAP);
        if (after == null)  return new Position(before.value + DEFAULT_GAP);
        return new Position((before.value + after.value) / 2.0);
    }

    public boolean isBefore(Position other) { return this.value < other.value; }
    public boolean isAfter(Position other)  { return this.value > other.value; }
}
