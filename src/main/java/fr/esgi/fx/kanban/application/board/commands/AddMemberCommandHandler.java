package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.board.ports.UserExistenceChecker;
import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public final class AddMemberCommandHandler implements ResultingCommandHandler<AddMemberCommand, UserId> {
    BoardRepository repository;
    UserExistenceChecker userExistenceChecker;

    public AddMemberCommandHandler(BoardRepository repository, UserExistenceChecker userExistenceChecker) {
        this.repository = repository;
        this.userExistenceChecker = userExistenceChecker;
    }

    @Override
    public UserId handle(AddMemberCommand command) {
        if (!userExistenceChecker.exists(command.memberId())) {
            throw new BoardException.UnknownUser(command.memberId());
        }

        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.OWNER);

        board.addMember(command.memberId());

        repository.save(board);

        return command.memberId();
    }
}
