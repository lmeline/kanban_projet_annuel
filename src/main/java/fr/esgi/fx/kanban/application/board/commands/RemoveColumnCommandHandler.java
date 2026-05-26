package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.ports.TaskDependenciesChecker;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;

/**
 * Command handler responsible for removing a column from a board.
 * Authorization is restricted to ADMIN role or above. The removal is refused
 * if any task references the column ({@link TaskDependenciesChecker}), and
 * the aggregate further protects the invariant of at least one column per board.
 */
public final class RemoveColumnCommandHandler implements CommandHandler<RemoveColumnCommand> {
    private final BoardRepository repository;
    private final TaskDependenciesChecker taskDependenciesChecker;

    public RemoveColumnCommandHandler(BoardRepository repository, TaskDependenciesChecker taskDependenciesChecker) {
        this.repository = repository;
        this.taskDependenciesChecker = taskDependenciesChecker;
    }

    @Override
    public void handle(RemoveColumnCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        Column column = board.findColumnById(command.columnToDeleteId());

        if (taskDependenciesChecker.columnHasDependencies(column.id())) {
            throw new BoardException.ColumnHasDependencies(column.label());
        }

        board.removeColumn(column.id());
        repository.save(board);
    }
}
