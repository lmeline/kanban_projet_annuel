package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.ports.MemberAssignmentCleaner;
import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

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
