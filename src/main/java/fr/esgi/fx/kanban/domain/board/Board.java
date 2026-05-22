package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.shared.valueobjects.RichTimeStamps;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root representing a kanban board.
 * Holds the board's identity, presentation (title and color), membership, columns,
 * task types and lifecycle timestamps.
 *
 * <p>This class is the consistency boundary for any structural change applied to a board:
 * mutations must go through its business methods so invariants are upheld.</p>
 *
 * <p>Behavioural methods (rename, addColumn, addMember, ...) are introduced incrementally
 * across upcoming commits — this file currently exposes the state and the rehydration
 * factory required by the read paths.</p>
 */
public class Board {

    /** Maximum number of columns allowed in a single board. */
    public static final int MAX_COLUMN_NUMBER = 5;

    private final BoardId id;
    private BoardTitle title;
    private Color color;
    private List<BoardMember> members;
    private List<Column> columns;
    private List<TaskType> taskTypes;
    private RichTimeStamps timeStamps;

    /**
     * Internal constructor for the Board aggregate.
     * Enforces defensive copying of lists to protect internal state.
     */
    private Board(
            BoardId id,
            BoardTitle title,
            Color color,
            List<BoardMember> members,
            List<Column> columns,
            List<TaskType> taskTypes,
            RichTimeStamps timeStamps
    ) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
        this.color = Objects.requireNonNull(color, "color");
        this.members = new ArrayList<>(Objects.requireNonNull(members, "members"));
        this.columns = new ArrayList<>(Objects.requireNonNull(columns, "columns"));
        this.taskTypes = new ArrayList<>(Objects.requireNonNull(taskTypes, "taskTypes"));
        this.timeStamps = Objects.requireNonNull(timeStamps, "timeStamps");
        validateInvariants();
    }

    /**
     * Enforces the structural invariants of the aggregate: at least one column,
     * at least one task type, and at least one OWNER among the members.
     * Called from the constructor so any entry point (rehydration or future creation)
     * that would yield an invalid Board fails fast.
     */
    private void validateInvariants() {
        if (this.columns.isEmpty()) throw new BoardException.NoColumns();
        if (this.taskTypes.isEmpty()) throw new BoardException.NoTaskTypes();
        if (this.members.stream().noneMatch(m -> m.role() == BoardRole.OWNER)) {
            throw new BoardException.NoOwner();
        }
    }

    /**
     * Rehydrates a Board aggregate from its persisted state.
     * This factory is intended for use by the infrastructure layer (e.g., repositories).
     *
     * @param id         The unique identifier of the board.
     * @param title      The board's title.
     * @param color      The board's representative color.
     * @param members    The list of board members.
     * @param columns    The list of columns within the board.
     * @param taskTypes  The list of available task types.
     * @param timeStamps Lifecycle timestamps.
     * @return A restored Board aggregate instance.
     */
    public static Board restore(
            BoardId id,
            BoardTitle title,
            Color color,
            List<BoardMember> members,
            List<Column> columns,
            List<TaskType> taskTypes,
            RichTimeStamps timeStamps
    ) {
        return new Board(id, title, color, members, columns, taskTypes, timeStamps);
    }

    /** @return The unique identifier of this board. */
    public BoardId id() { return this.id; }

    /** @return The current title of the board. */
    public BoardTitle title() { return this.title; }

    /** @return The representative color of the board. */
    public Color color() { return this.color; }

    /**
     * Returns an immutable snapshot of the current members.
     * Mutation of the returned list will not affect the aggregate.
     *
     * @return A list of {@link BoardMember}.
     */
    public List<BoardMember> members() { return List.copyOf(this.members); }

    /**
     * Returns an immutable snapshot of the current columns.
     *
     * @return A list of {@link Column}.
     */
    public List<Column> columns() { return List.copyOf(this.columns); }

    /**
     * Returns an immutable snapshot of the current task types.
     *
     * @return A list of {@link TaskType}.
     */
    public List<TaskType> taskTypes() { return List.copyOf(this.taskTypes); }

    /** @return The lifecycle timestamps for this board. */
    public RichTimeStamps timeStamps() { return this.timeStamps; }

    /*----------------------------------------
        BUSINESS METHODS
     ---------------------------------------*/

    /**
     * Renames the board.
     * Updates the last modified timestamp.
     *
     * @param newTitle The new title for the board.
     */
    public void rename(BoardTitle newTitle) {
        this.title = Objects.requireNonNull(newTitle, "newTitle");
        touchModified();
    }

    /**
     * Changes the board's representative color.
     * Updates the last modified timestamp.
     *
     * @param newColor The new color for the board.
     */
    public void changeColor(Color newColor) {
        this.color = Objects.requireNonNull(newColor, "newColor");
        touchModified();
    }

    /**
     * Ensures that a specific user has at least the required role on this board.
     *
     * @param memberId The ID of the user to check.
     * @param minimum  The minimum required role level.
     * @throws BoardException.Unauthorized if the user is not a member or lacks the required role.
     */
    public void requireRole(UserId memberId, BoardRole minimum) {
        if (!this.findMemberById(memberId).role().isAtLeast(minimum)) {
            throw new BoardException.Unauthorized();
        }
    }

    // Task Types

    public TaskTypeId addTaskType(Label label, Color color) {
        boolean labelAlreadyTaken = this.taskTypes.stream()
                .anyMatch(tt -> tt.label().equals(label));
        if (labelAlreadyTaken) throw new BoardException.TaskTypeLabelAlreadyTaken(label);

        boolean colorAlreadyTaken = this.taskTypes.stream()
                .anyMatch(tt -> tt.color().equals(color));
        if (colorAlreadyTaken) throw new BoardException.TaskTypeColorAlreadyTaken(color);

        TaskType newTaskType = TaskType.create(label, color);
        taskTypes.add(newTaskType);

        touchModified();

        return newTaskType.id();
    }

    public void renameTaskType(Label newLabel, TaskTypeId taskTypeId) {
        boolean labelAlreadyTaken = this.taskTypes.stream()
                .filter(tt -> !tt.id().equals(taskTypeId))
                .anyMatch(tt -> tt.label().equals(newLabel));

        if (labelAlreadyTaken) throw new BoardException.TaskTypeLabelAlreadyTaken(newLabel);

        this.findTaskTypeById(taskTypeId).rename(newLabel);

        touchModified();
    }

    public void changeTaskTypeColor(Color newColor, TaskTypeId taskTypeId) {
        boolean colorAlreadyTaken = this.taskTypes.stream()
                .filter(tt -> !tt.id().equals(taskTypeId))
                .anyMatch(tt -> tt.color().equals(newColor));

        if (colorAlreadyTaken) throw new BoardException.TaskTypeColorAlreadyTaken(newColor);

        this.findTaskTypeById(taskTypeId).changeColor(newColor);

        touchModified();
    }

    public void removeTaskType(TaskTypeId taskTypeId) {
        if (taskTypes.size() <= 1) throw new BoardException.LastTaskTypeProtected(taskTypeId);
        taskTypes.remove(findTaskTypeById(taskTypeId));
        touchModified();
    }

    /*----------------------------------------
        UTILS METHODS
     ---------------------------------------*/

    /**
     * Internal helper to update the modified timestamp.
     */
    private void touchModified() {
        timeStamps = timeStamps.touchModified();
    }

    /**
     * Finds a member by their user ID.
     *
     * @param memberId The ID to look for.
     * @return The found {@link BoardMember}.
     * @throws BoardException.MemberNotFound if the user is not part of this board.
     */
    private BoardMember findMemberById(UserId memberId) {
        return this.members.stream()
                .filter(m -> m.id().equals(memberId))
                .findFirst()
                .orElseThrow(() -> new BoardException.MemberNotFound(memberId));
    }

    private TaskType findTaskTypeById(TaskTypeId taskTypeId) {
        return this.taskTypes.stream()
                .filter(tt -> tt.id().equals(taskTypeId))
                .findFirst()
                .orElseThrow(() -> new BoardException.TaskTypeNotFound(taskTypeId));
    }

    /**
     * Identity equality: two Boards are equal if they share the same ID.
     * Transient boards (ID == null) are only equal by reference.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Board board)) return false;
        if (id == null || board.id == null) return false;
        return id.equals(board.id);
    }

    /** @return A hash code based on the board's identity. */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
