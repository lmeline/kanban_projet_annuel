package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.board.ports.UserExistenceChecker;
import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

/**
 * Command handler responsible for adding a new member to a board.
 * Authorization is restricted to the OWNER role. The user to add must reference
 * an existing identity (validated via {@link UserExistenceChecker}); the new
 * member is added with the {@link BoardRole#MEMBER} role by default.
 */
public final class AddMemberCommandHandler implements ResultingCommandHandler<AddMemberCommand, UserId> {
    BoardRepository repository;
    UserExistenceChecker userExistenceChecker;

    public AddMemberCommandHandler(BoardRepository repository, UserExistenceChecker userExistenceChecker) {
        this.repository = repository;
        this.userExistenceChecker = userExistenceChecker;
    }

    /**
     * @return The identity of the user just added as member.
     */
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
