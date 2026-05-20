package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;

import java.util.Objects;

/**
 * TaskType entity belonging to a {@link Board} aggregate.
 * Describes a category that tasks of this board can be tagged with (e.g. "Bug", "Feature").
 * A null id signals a task type that has not been persisted yet.
 */
public class TaskType {

    private final TaskTypeId id;
    private Label label;
    private Color color;

    private TaskType(TaskTypeId id, Label label, Color color) {
        this.id = id;
        this.label = Objects.requireNonNull(label, "label");
        this.color = Objects.requireNonNull(color, "color");
    }

    /**
     * Builds a brand new task type not yet persisted (id will be assigned on save).
     *
     * @param label The task type's label.
     * @param color The task type's representative color.
     * @return A new transient TaskType instance.
     */
    public static TaskType create(Label label, Color color) {
        return new TaskType(null, label, color);
    }

    /**
     * Rehydrates a persisted task type from its stored representation.
     *
     * @param id    The task type's identity.
     * @param label The task type's label.
     * @param color The task type's color.
     * @return A restored TaskType instance.
     */
    public static TaskType restore(TaskTypeId id, Label label, Color color) {
        return new TaskType(id, label, color);
    }

    /** @return The task type's identity (null if transient). */
    public TaskTypeId id() { return this.id; }

    /** @return The task type's current label. */
    public Label label() { return this.label; }

    /** @return The task type's current color. */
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

    /** Identity equality based on the task type id; transient instances (id == null) only equal themselves by reference. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskType taskType)) return false;
        if (id == null || taskType.id == null) return false;
        return id.equals(taskType.id);
    }

    /** @return A hash code based on the task type identity. */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
