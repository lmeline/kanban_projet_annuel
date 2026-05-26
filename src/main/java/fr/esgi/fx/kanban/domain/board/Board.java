package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Position;
import fr.esgi.fx.kanban.domain.shared.valueobjects.TimeStamps;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
    private TimeStamps timeStamps;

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
            TimeStamps timeStamps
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
            TimeStamps timeStamps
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
    public TimeStamps timeStamps() { return this.timeStamps; }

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

    // Members

    /**
     * Ensures that a specific user has at least the required role on this board.
     *
     * @param memberId The ID of the user to check.
     * @param minimum  The minimum required role level.
     * @throws BoardException.Unauthorized if the user is not a member of the board,
     *         or is a member but lacks the required role.
     */
    public void requireRole(UserId memberId, BoardRole minimum) {
        BoardMember member = findMemberById(memberId)
                .orElseThrow(BoardException.Unauthorized::new);
        if (!member.role().isAtLeast(minimum)) {
            throw new BoardException.Unauthorized();
        }
    }

    /**
     * Adds a new member to this board. The new member is assigned the
     * {@link BoardRole#MEMBER} role by default.
     *
     * @param newMemberId The ID of the user to add.
     * @throws BoardException.MemberAlreadyPresent if the user is already a member of this board.
     */
    public void addMember(UserId newMemberId) {
        findMemberById(newMemberId)
                .ifPresent((m) -> {
                    throw new BoardException.MemberAlreadyPresent(m.id());}
                );

        members.add(BoardMember.of(newMemberId, BoardRole.MEMBER));
    }

    /**
     * Changes the role of an existing member. The OWNER role can neither be assigned
     * through this method nor stripped from its current holder — both are reserved
     * to an explicit ownership transfer.
     *
     * @param memberId The ID of the member whose role is being changed.
     * @param newRole  The new role to assign to the member.
     * @throws BoardException.OwnerAssignmentForbidden if {@code newRole} is OWNER.
     * @throws BoardException.MemberNotFound           if no member matches {@code memberId}.
     * @throws BoardException.OwnerProtected           if the targeted member is the OWNER.
     */
    public void changeMemberRole(UserId memberId, BoardRole newRole) {
        if (newRole.equals(BoardRole.OWNER)) {
            throw new BoardException.OwnerAssignmentForbidden();
        }

        BoardMember member = findMemberById(memberId)
                .orElseThrow(() -> new BoardException.MemberNotFound(memberId));

        if (member.role().equals(BoardRole.OWNER)) {
            throw new BoardException.OwnerProtected();
        }

        member.changeRole(newRole);
    }

    /**
     * Removes an existing member from this board. The OWNER cannot be removed —
     * the role must first be transferred through an explicit ownership transfer.
     *
     * @param memberToRemoveId The ID of the member to remove.
     * @throws BoardException.MemberNotFound if no member matches {@code memberToRemoveId}.
     * @throws BoardException.OwnerProtected if the targeted member is the OWNER.
     */
    public void removeMember(UserId memberToRemoveId) {
        BoardMember member = findMemberById(memberToRemoveId)
                .orElseThrow(() -> new BoardException.MemberNotFound(memberToRemoveId));

        if (member.role().equals(BoardRole.OWNER)) throw new BoardException.OwnerProtected();

        members.remove(member);
    }

    // Task Types

    /**
     * Adds a new task type to this board. The identity is generated by the domain
     * so the caller knows it upfront, without needing a round-trip to persistence.
     *
     * @param label Label of the new task type, must be unique within the board.
     * @param color Color of the new task type, must be unique within the board.
     * @return The identity of the freshly created task type.
     * @throws BoardException.TaskTypeLabelAlreadyTaken if another task type already uses {@code label}.
     * @throws BoardException.TaskTypeColorAlreadyTaken if another task type already uses {@code color}.
     */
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

    /**
     * Updates both the label and the color of an existing task type in one atomic operation.
     *
     * <p>All preconditions are checked before any mutation is applied, ensuring the aggregate
     * cannot end up in a partial state if one of the uniqueness checks fails.</p>
     *
     * @param taskTypeId Identity of the task type to update.
     * @param newLabel   New label, must be unique within the board (excluding self).
     * @param newColor   New color, must be unique within the board (excluding self).
     * @throws BoardException.TaskTypeNotFound          if no task type matches {@code taskTypeId}.
     * @throws BoardException.TaskTypeLabelAlreadyTaken if another task type already uses {@code newLabel}.
     * @throws BoardException.TaskTypeColorAlreadyTaken if another task type already uses {@code newColor}.
     */
    public void updateTaskTypeInfos(TaskTypeId taskTypeId, Label newLabel, Color newColor) {
        TaskType target = findTaskTypeById(taskTypeId);

        boolean labelAlreadyTaken = this.taskTypes.stream()
                .filter(tt -> !tt.id().equals(taskTypeId))
                .anyMatch(tt -> tt.label().equals(newLabel));
        if (labelAlreadyTaken) throw new BoardException.TaskTypeLabelAlreadyTaken(newLabel);

        boolean colorAlreadyTaken = this.taskTypes.stream()
                .filter(tt -> !tt.id().equals(taskTypeId))
                .anyMatch(tt -> tt.color().equals(newColor));
        if (colorAlreadyTaken) throw new BoardException.TaskTypeColorAlreadyTaken(newColor);

        target.rename(newLabel);
        target.changeColor(newColor);

        touchModified();
    }

    /**
     * Removes a task type from this board. The aggregate enforces the invariant
     * of at least one task type per board, refusing the removal otherwise.
     *
     * @param taskTypeId Identity of the task type to remove.
     * @throws BoardException.LastTaskTypeProtected if removing would leave the board without any task type.
     * @throws BoardException.TaskTypeNotFound      if no task type matches {@code taskTypeId}.
     */
    public void removeTaskType(TaskTypeId taskTypeId) {
        TaskType taskType = findTaskTypeById(taskTypeId);

        if (taskTypes.size() <= 1) throw new BoardException.LastTaskTypeProtected(taskType.label());

        taskTypes.remove(taskType);

        touchModified();
    }

    // Columns

    /**
     * Adds a new column to this board. The identity is generated by the domain
     * so the caller knows it upfront, without needing a round-trip to persistence.
     * The new column is appended at the end (position = current size + 1).
     *
     * @param label Label of the new column, must be unique within the board.
     * @param color Color of the new column, must be unique within the board.
     * @return The identity of the freshly created column.
     * @throws BoardException.MaxColumnReached         if the board already holds {@link #MAX_COLUMN_NUMBER} columns.
     * @throws BoardException.ColumnLabelAlreadyTaken  if another column already uses {@code label}.
     * @throws BoardException.ColumnColorAlreadyTaken  if another column already uses {@code color}.
     */
    public ColumnId addColumn(Label label, Color color) {
        if (columns.size() >= MAX_COLUMN_NUMBER) throw new BoardException.MaxColumnReached(MAX_COLUMN_NUMBER);

        boolean labelAlreadyTaken = this.columns.stream()
                .anyMatch(c -> c.label().equals(label));
        if (labelAlreadyTaken) throw new BoardException.ColumnLabelAlreadyTaken(label);

        boolean colorAlreadyTaken = this.columns.stream()
                .anyMatch(c -> c.color().equals(color));
        if (colorAlreadyTaken) throw new BoardException.ColumnColorAlreadyTaken(color);

        Column column = Column.create(label, color, Position.fromInt(columns.size() + 1));

        columns.add(column);

        touchModified();

        return column.id();
    }

    /**
     * Updates both the label and the color of an existing column in one atomic operation.
     *
     * <p>All preconditions are checked before any mutation is applied, ensuring the aggregate
     * cannot end up in a partial state if one of the uniqueness checks fails.</p>
     *
     * @param columnId Identity of the column to update.
     * @param newLabel New label, must be unique within the board (excluding self).
     * @param newColor New color, must be unique within the board (excluding self).
     * @throws BoardException.ColumnNotFound          if no column matches {@code columnId}.
     * @throws BoardException.ColumnLabelAlreadyTaken if another column already uses {@code newLabel}.
     * @throws BoardException.ColumnColorAlreadyTaken if another column already uses {@code newColor}.
     */
    public void updateColumnInfos(ColumnId columnId, Label newLabel, Color newColor) {
        Column column = findColumnById(columnId);

        boolean labelAlreadyTaken = this.columns.stream()
                .filter(c -> !c.id().equals(columnId))
                .anyMatch(c -> c.label().equals(newLabel));
        if (labelAlreadyTaken) throw new BoardException.ColumnLabelAlreadyTaken(newLabel);

        boolean colorAlreadyTaken = this.columns.stream()
                .filter(c -> !c.id().equals(columnId))
                .anyMatch(c -> c.color().equals(newColor));
        if (colorAlreadyTaken) throw new BoardException.ColumnColorAlreadyTaken(newColor);

        column.rename(newLabel);
        column.changeColor(newColor);

        touchModified();
    }

    /**
     * Removes a column from this board. The aggregate enforces the invariant
     * of at least one column per board, refusing the removal otherwise.
     * The cross-aggregate check « no task references this column » is performed
     * by the application layer before calling this method.
     *
     * @param columnId Identity of the column to remove.
     * @throws BoardException.ColumnNotFound        if no column matches {@code columnId}.
     * @throws BoardException.LastColumnProtected   if removing would leave the board without any column.
     */
    public void removeColumn(ColumnId columnId) {
        Column column = findColumnById(columnId);

        if (columns.size() <= 1) throw new BoardException.LastColumnProtected(column.label());

        columns.remove(column);

        touchModified();
    }

    /**
     * Reorders the columns of this board according to the given list. The provided
     * list must contain exactly the same set of column identities as the board
     * (no missing, extra or duplicate id) — partial reorders are refused to avoid
     * ambiguity. Positions are reassigned sequentially from 1 to {@code n} following
     * the order of the list.
     *
     * @param orderedColumnIds Column identities in their desired final order.
     * @throws BoardException.ColumnReorderMismatch if the list does not contain
     *         exactly the current column identities of the board.
     */
    public void rearrangeColumns(List<ColumnId> orderedColumnIds) {
        if (orderedColumnIds == null || orderedColumnIds.size() != columns.size()
                || !new java.util.HashSet<>(orderedColumnIds).equals(
                        columns.stream().map(Column::id).collect(java.util.stream.Collectors.toSet()))) {
            throw new BoardException.ColumnReorderMismatch();
        }

        List<Column> reordered = new ArrayList<>(columns.size());
        for (int i = 0; i < orderedColumnIds.size(); i++) {
            Column column = findColumnById(orderedColumnIds.get(i));
            column.changePosition(Position.fromInt(i + 1));
            reordered.add(column);
        }

        columns.clear();
        columns.addAll(reordered);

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
     * @return An optional value of the result {@link Optional<BoardMember>}.
     */
    private Optional<BoardMember> findMemberById(UserId memberId) {
        return this.members.stream()
                .filter(m -> m.id().equals(memberId))
                .findFirst();
    }

    /**
     * Finds a member by their user ID.
     *
     * @param taskTypeId The ID to look for.
     * @return The found {@link TaskType}.
     * @throws BoardException.TaskTypeNotFound if the user is not part of this board.
     */
    public TaskType findTaskTypeById(TaskTypeId taskTypeId) {
        return this.taskTypes.stream()
                .filter(tt -> tt.id().equals(taskTypeId))
                .findFirst()
                .orElseThrow(() -> new BoardException.TaskTypeNotFound(taskTypeId));
    }

    /**
     * Finds a column by its identity.
     *
     * @param columnId The ID to look for.
     * @return The matching {@link Column}.
     * @throws BoardException.ColumnNotFound if no column matches {@code columnId}.
     */
    public Column findColumnById(ColumnId columnId) {
        return this.columns.stream()
                .filter(c -> c.id().equals(columnId))
                .findFirst()
                .orElseThrow(() -> new BoardException.ColumnNotFound(columnId));
    }


    /**
     * Identity equality: two Boards are equal if they share the same ID.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Board board)) return false;
        return id.equals(board.id);
    }

    /** @return A hash code based on the board's identity. */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
