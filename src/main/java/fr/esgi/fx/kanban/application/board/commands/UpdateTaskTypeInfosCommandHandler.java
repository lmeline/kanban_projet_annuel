package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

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

        board.renameTaskType(command.label(), command.taskTypeId());
        board.changeTaskTypeColor(command.color(), command.taskTypeId());

        repository.save(board);
    }
}
