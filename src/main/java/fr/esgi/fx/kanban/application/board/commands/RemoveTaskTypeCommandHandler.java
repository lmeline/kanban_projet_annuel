package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.board.ports.TaskTypeDependenciesChecker;
import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

/**
 * Command handler responsible for removing a task type from a board.
 * Authorization is restricted to ADMIN role or above. The removal is refused
 * if any task references the type ({@link TaskTypeDependenciesChecker}), and
 * the aggregate further protects the invariant of at least one task type per board.
 */
public final class RemoveTaskTypeCommandHandler implements CommandHandler<RemoveTaskTypeCommand> {
    private final BoardRepository repository;
    private final TaskTypeDependenciesChecker taskTypeDependenciesChecker;

    public RemoveTaskTypeCommandHandler(BoardRepository repository, TaskTypeDependenciesChecker taskTypeDependenciesChecker) {
        this.repository = repository;
        this.taskTypeDependenciesChecker = taskTypeDependenciesChecker;
    }

    @Override
    public void handle(RemoveTaskTypeCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        if (taskTypeDependenciesChecker.hasDependencies(command.taskTypeToDeleteId())) {
            throw new BoardException.TaskTypeHasDependencies(
                    board.findTaskTypeById(command.taskTypeToDeleteId()).label()
            );
        }

        board.removeTaskType(command.taskTypeToDeleteId());

        repository.save(board);
    }
}
