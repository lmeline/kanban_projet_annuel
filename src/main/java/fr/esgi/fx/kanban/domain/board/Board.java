package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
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

    public static final int MAX_COLUMN_NUMBER = 5;

    private final BoardId id;
    private BoardTitle title;
    private Color color;
    private List<BoardMember> members;
    private List<Column> columns;
    private List<TaskType> taskTypes;
    private RichTimeStamps timeStamps;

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
        // Defensive copies: callers cannot mutate the internal lists after construction.
        this.members = new ArrayList<>(Objects.requireNonNull(members, "members"));
        this.columns = new ArrayList<>(Objects.requireNonNull(columns, "columns"));
        this.taskTypes = new ArrayList<>(Objects.requireNonNull(taskTypes, "taskTypes"));
        this.timeStamps = Objects.requireNonNull(timeStamps, "timeStamps");
    }

    /**
     * Rehydrates a Board aggregate from its persisted state.
     * Reserved for the infrastructure layer (row mappers).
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

    public BoardId id() { return this.id; }

    public BoardTitle title() { return this.title; }

    public Color color() { return this.color; }

    /** Returns an immutable snapshot of the current members. */
    public List<BoardMember> members() { return List.copyOf(this.members); }

    /** Returns an immutable snapshot of the current columns. */
    public List<Column> columns() { return List.copyOf(this.columns); }

    /** Returns an immutable snapshot of the current task types. */
    public List<TaskType> taskTypes() { return List.copyOf(this.taskTypes); }

    public RichTimeStamps timeStamps() { return this.timeStamps; }

    /*----------------------------------------
        BUSINESS METHODS
     ---------------------------------------*/
    // BOARD

    public void rename(BoardTitle newTitle) {
        this.title = Objects.requireNonNull(newTitle, "newTitle");
        touchModified();
    }

    public void changeColor(Color newColor) {
        this.color = Objects.requireNonNull(newColor, "newColor");
        touchModified();
    }

    // MEMBERS

    public void requireRole(UserId memberId, BoardRole minimum) {
        if (!this.findMemberById(memberId).role().isAtLeast(minimum)) {
            throw new BoardException.Unauthorized();
        }
    }

    /*----------------------------------------
        UTILS METHODS
     ---------------------------------------*/

    private void touchModified() {
        timeStamps = timeStamps.touchModified();
    }

    private BoardMember findMemberById(UserId memberId) {
        return this.members.stream()
                .filter(m -> m.id().equals(memberId))
                .findFirst()
                .orElseThrow(() -> new BoardException.MemberNotFound(memberId));
    }

    /**
     * Identity equality: two Boards are equal when they share the same id.
     * Transient boards (id == null) are never equal to anything but themselves by reference.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Board board)) return false;
        if (id == null || board.id == null) return false;
        return id.equals(board.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
