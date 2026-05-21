package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.PositionException;

public record Position(Integer value) implements Comparable<Position> {
    public Position {
        if (value == null || value.equals(0)) {
            throw new PositionException.NullValue();
        }
    }

    public static Position fromInt(Integer value) { return new Position(value); }

    @Override
    public int compareTo(Position o) {
        return Integer.compare(this.value, o.value);
    }
}
