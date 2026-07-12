package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

/**
 * Creates a new board with a generic default structure, and returns its id.
 *
 * <p>Creation is idempotent on the supplied board id: if a board already exists
 * for it the call is a no-op. This keeps the use case safe to replay, which the
 * at-least-once outbox delivery of the post-payment listener relies on.</p>
 */
public final class CreateBoardCommandHandler implements ResultingCommandHandler<CreateBoardCommand, BoardId> {

    private final BoardRepository boardRepository;

    public CreateBoardCommandHandler(BoardRepository boardRepository) {
        this.boardRepository = boardRepository;
    }

    @Override
    public BoardId handle(CreateBoardCommand command) {
        if (boardRepository.findById(command.boardId()).isPresent()) {
            return command.boardId();
        }

        Board board = Board.create(command.boardId(), command.title(), command.color(), command.owner());
        boardRepository.create(board);
        return board.id();
    }
}
