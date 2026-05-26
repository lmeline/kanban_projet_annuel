package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.ports.MemberAssignmentCleaner;
import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

/**
 * Command handler responsible for removing a member from a board.
 * A user is always allowed to remove themselves (« leave »); removing another
 * member (« kick ») is restricted to the OWNER role. The OWNER itself cannot
 * be removed by either path — the aggregate rejects it.
 *
 * <p>After the aggregate is mutated, the {@link MemberAssignmentCleaner} is invoked
 * to nullify the removed member's task assignments before the board is persisted,
 * so the post-condition « no task is assigned to a non-member » is upheld.</p>
 */
public final class RemoveMemberCommandHandler implements CommandHandler<RemoveMemberCommand> {
    private final BoardRepository repository;
    private final MemberAssignmentCleaner memberAssignmentCleaner;

    public RemoveMemberCommandHandler(BoardRepository repository, MemberAssignmentCleaner memberAssignmentCleaner) {
        this.repository = repository;
        this.memberAssignmentCleaner = memberAssignmentCleaner;
    }

    @Override
    public void handle(RemoveMemberCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        if(!command.memberId().equals(command.authorId())) {
            board.requireRole(command.authorId(), BoardRole.OWNER);
        }

        board.removeMember(command.memberId());

        memberAssignmentCleaner.unassignRelatedTasks(board.id(), command.memberId());

        repository.save(board);
    }
}
