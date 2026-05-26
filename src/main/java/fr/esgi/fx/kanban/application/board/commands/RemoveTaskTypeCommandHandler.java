package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.ports.TaskDependenciesChecker;
import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

/**
 * Command handler responsible for removing a task type from a board.
 * Authorization is restricted to ADMIN role or above. The removal is refused
 * if any task references the type ({@link TaskDependenciesChecker}), and
 * the aggregate further protects the invariant of at least one task type per board.
 */
public final class RemoveTaskTypeCommandHandler implements CommandHandler<RemoveTaskTypeCommand> {
    private final BoardRepository repository;
    private final TaskDependenciesChecker taskDependenciesChecker;

    public RemoveTaskTypeCommandHandler(BoardRepository repository, TaskDependenciesChecker taskDependenciesChecker) {
        this.repository = repository;
        this.taskDependenciesChecker = taskDependenciesChecker;
    }

    @Override
    public void handle(RemoveTaskTypeCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        TaskType taskType = board.findTaskTypeById(command.taskTypeToDeleteId());

        if (taskDependenciesChecker.taskTypeHasDependencies(taskType.id())) {
            throw new BoardException.TaskTypeHasDependencies(taskType.label());
        }

        board.removeTaskType(taskType.id());

        repository.save(board);
    }
}
