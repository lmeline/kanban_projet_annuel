package fr.esgi.fx.kanban.application.purchase.listeners;

import fr.esgi.fx.kanban.application.board.commands.CreateBoardCommand;
import fr.esgi.fx.kanban.application.board.commands.CreateBoardCommandHandler;
import fr.esgi.fx.kanban.domain.purchase.events.BoardPurchaseConfirmedEvent;

/**
 * Reacts to a confirmed board purchase by creating the paid-for board. This is the
 * integration seam between the purchase context (which emits the event) and the
 * board context (which owns board creation).
 */
public final class BoardPurchaseConfirmedListener {

    private final CreateBoardCommandHandler createBoardCommandHandler;

    public BoardPurchaseConfirmedListener(CreateBoardCommandHandler createBoardCommandHandler) {
        this.createBoardCommandHandler = createBoardCommandHandler;
    }

    public void handle(BoardPurchaseConfirmedEvent event) {
        createBoardCommandHandler.handle(
                new CreateBoardCommand(event.boardId(), event.userId(), event.title(), event.color()));
    }
}
