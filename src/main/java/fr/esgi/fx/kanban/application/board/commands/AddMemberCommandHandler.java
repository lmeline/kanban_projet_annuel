package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public final class AddMemberCommandHandler implements ResultingCommandHandler<AddMemberCommand, UserId> {
    BoardRepository repository;

    public AddMemberCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserId handle(AddMemberCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.OWNER);

        board.addMember(command.memberId());

        repository.save(board);

        return command.memberId();
    }
}
