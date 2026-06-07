package fr.esgi.fx.kanban.domain.task.events;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.events.DomainEvent;
import fr.esgi.fx.kanban.domain.shared.events.EventId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Emitted by a {@link fr.esgi.fx.kanban.domain.task.Task} when its assignee changes
 * to a non-null user (initial assignment or re-assignment).
 *
 * <p>Carries the data the Task aggregate already owns ({@code taskId}, {@code title},
 * {@code boardId}) plus a reference to the newly assigned user ({@code assigneeId}).
 * Cross-aggregate data (assignee's email, username, board name) is intentionally
 * left out: listeners resolve those at processing time via their own query ports,
 * so the notification reflects the latest user state and the event stays
 * lightweight.</p>
 */
public record TaskAssignedEvent(
        EventId id,
        TaskId taskId,
        TaskTitle title,
        UserId assigneeId,
        BoardId boardId
) implements DomainEvent {

    /**
     * Emits a fresh event with a new {@link EventId}. Used by the aggregate at
     * emission time; the canonical constructor stays available for deserialization
     * (Jackson rebuilds the event from the outbox JSON payload, ID included).
     */
    public static TaskAssignedEvent create(TaskId taskId, TaskTitle title, UserId assigneeId, BoardId boardId) {
        return new TaskAssignedEvent(EventId.generate(), taskId, title, assigneeId, boardId);
    }
}
