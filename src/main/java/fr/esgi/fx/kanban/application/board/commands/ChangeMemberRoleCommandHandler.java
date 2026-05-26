package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

public final class ChangeMemberRoleCommandHandler implements CommandHandler<ChangeMemberRoleCommand> {
    private final BoardRepository repository;

    public ChangeMemberRoleCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(ChangeMemberRoleCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.OWNER);

        board.changeMemberRole(command.memberId(), command.newRole());

        repository.save(board);
    }
}
