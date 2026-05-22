package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

/**
 * Command handler responsible for updating both the label and the color of an
 * existing task type within a board. Authorization is restricted to ADMIN role
 * or above, and the update is applied atomically by the aggregate.
 */
public final class UpdateTaskTypeInfosCommandHandler implements CommandHandler<UpdateTaskTypeInfosCommand> {
    private final BoardRepository repository;

    public UpdateTaskTypeInfosCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(UpdateTaskTypeInfosCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        board.updateTaskTypeInfos(command.taskTypeId(), command.label(), command.color());

        repository.save(board);
    }
}
