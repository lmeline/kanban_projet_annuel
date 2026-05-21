package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

public final class AddTaskTypeCommandHandler implements CommandHandler<AddTaskTypeCommand> {
    private final BoardRepository repository;

    public AddTaskTypeCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(AddTaskTypeCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        board.addTaskType(command.label(), command.color());

        repository.save(board);
    }
}
