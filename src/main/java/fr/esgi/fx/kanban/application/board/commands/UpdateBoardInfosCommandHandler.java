package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

public final class UpdateBoardInfosCommandHandler implements CommandHandler<UpdateBoardInfosCommand> {
    private final BoardRepository repository;

    public UpdateBoardInfosCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(UpdateBoardInfosCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        board.rename(command.title());
        board.changeColor(command.color());

        repository.save(board);
    }
}
