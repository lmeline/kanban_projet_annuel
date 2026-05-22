package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;

public final class AddTaskTypeCommandHandler implements ResultingCommandHandler<AddTaskTypeCommand, TaskTypeId> {
    private final BoardRepository repository;

    public AddTaskTypeCommandHandler(BoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public TaskTypeId handle(AddTaskTypeCommand command) {
        Board board = repository.findById(command.boardId())
                .orElseThrow(() -> new BoardException.NotFound(command.boardId()));

        board.requireRole(command.authorId(), BoardRole.ADMIN);

        TaskTypeId newTaskTypeId = board.addTaskType(command.label(), command.color());

        repository.save(board);

        return newTaskTypeId;
    }
}
