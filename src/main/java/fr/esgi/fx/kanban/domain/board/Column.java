package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;

import java.util.Objects;

/**
 * Column entity belonging to a {@link Board} aggregate.
 * Holds the column's label, color and position within the board.
 * A null id signals a column that has not been persisted yet.
 */
public class Column {

    private final ColumnId id;
    private Label label;
    private Color color;

    private Column(ColumnId id, Label label, Color color) {
        this.id = id;
        this.label = Objects.requireNonNull(label, "label");
        this.color = Objects.requireNonNull(color, "color");
    }

    /**
     * Builds a brand new column with its identity assigned upfront.
     *
     * @param label    The column's label.
     * @param color    The column's representative color.
     * @return A new Column instance.
     */
    public static Column create(Label label, Color color) {
        return new Column(ColumnId.generate(), label, color);
    }

    /**
     * Rehydrates a persisted column from its stored representation.
     *
     * @param id       The column's identity.
     * @param label    The column's label.
     * @param color    The column's representative color.
     * @return A restored Column instance.
     */
    public static Column restore(ColumnId id, Label label, Color color) {
        return new Column(id, label, color);
    }

    /** @return The column's identity (null if transient). */
    public ColumnId id() { return this.id; }

    /** @return The column's current label. */
    public Label label() { return this.label; }

    /** @return The column's current color. */
    public Color color() { return this.color; }

    /**
     * Replaces the label. Uniqueness within the board is enforced by the {@link Board} aggregate.
     *
     * @param newLabel The new label.
     */
    public void rename(Label newLabel) {
        this.label = Objects.requireNonNull(newLabel, "newLabel");
    }

    /**
     * Replaces the color. Uniqueness within the board is enforced by the {@link Board} aggregate.
     *
     * @param newColor The new color.
     */
    public void changeColor(Color newColor) {
        this.color = Objects.requireNonNull(newColor, "newColor");
    }

    /** Identity equality based on the column id; transient columns (id == null) only equal themselves by reference. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Column column)) return false;
        if (id == null || column.id == null) return false;
        return id.equals(column.id);
    }

    /** @return A hash code based on the column identity. */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
