package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

/**
 * Command handler responsible for reordering the columns of a board.
 * Authorization is restricted to ADMIN role or above. The reorder is applied
 * atomically by the aggregate, which also enforces the « full set match »
 * invariant on the provided list.
 */
public final class RearrangeColumnsCommandHandler implements CommandHandler<RearrangeColumnsCommand> {
    private final BoardRepository repository;

    public RearrangeColumnsCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(RearrangeColumnsCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        board.rearrangeColumns(command.orderedColumnIds());

        repository.save(board);
    }
}
