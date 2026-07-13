package fr.esgi.fx.kanban.domain.purchase.events;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.shared.events.DomainEvent;
import fr.esgi.fx.kanban.domain.shared.events.EventId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Emitted by a {@link fr.esgi.fx.kanban.domain.purchase.BoardPurchase} when its
 * payment is confirmed. Carries the data needed to materialize the paid-for board,
 * so a downstream listener can create it. The purchase context is otherwise unaware
 * of the board's internals.
 *
 * @param id     the event identity.
 * @param userId the buyer (future board OWNER).
 * @param title  the board title.
 * @param color  the board color.
 */
public record BoardPurchaseConfirmedEvent(
        EventId id,
        BoardId boardId,
        UserId userId,
        BoardTitle title,
        Color color
) implements DomainEvent {

    public static BoardPurchaseConfirmedEvent create(BoardId boardId, UserId userId, BoardTitle title, Color color) {
        return new BoardPurchaseConfirmedEvent(EventId.generate(), boardId, userId, title, color);
    }
}
