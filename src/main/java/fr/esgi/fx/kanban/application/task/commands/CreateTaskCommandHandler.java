package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.ports.TaskIntegrityChecker;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;

/**
 * Command handler responsible for creating a new task inside a board.
 *
 * <p>Authorisation: the author must be a member of the board.<br>
 * Integrity: the supplied column and task type must belong to that board.<br>
 * If an assignee is provided, that user must also be a member of the board.<br>
 * The position is appended at the end of the target column via the fractional
 * indexing helper {@link TaskRepository#positionBetween}.</p>
 */
public final class CreateTaskCommandHandler implements ResultingCommandHandler<CreateTaskCommand, TaskId> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;
    private final TaskIntegrityChecker integrityChecker;

    public CreateTaskCommandHandler(
            TaskRepository taskRepository,
            BoardMembershipChecker membershipChecker,
            TaskIntegrityChecker integrityChecker
    ) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
        this.integrityChecker = integrityChecker;
    }

    /**
     * @return The identity of the freshly created task.
     */
    @Override
    public TaskId handle(CreateTaskCommand command) {
        if (!membershipChecker.isMember(command.authorId(), command.boardId())) {
            throw new TaskException.Unauthorized();
        }

        if (!integrityChecker.hasValidIntegrity(command.boardId(), command.columnId(), command.taskTypeId())) {
            throw new TaskException.IntegrityViolation(command.boardId());
        }

        if (command.assigneeId() != null
                && !membershipChecker.isMember(command.assigneeId(), command.boardId())) {
            throw new TaskException.InvalidUser(command.assigneeId());
        }

        Position position = taskRepository.positionBetween(command.columnId(), null, null);

        Task task = Task.create(
                command.boardId(),
                command.title(),
                command.priority(),
                command.taskTypeId(),
                command.columnId(),
                position
        );

        if (command.assigneeId() != null) {
            task.assignUser(command.assigneeId());
        }

        taskRepository.create(task);

        return task.id();
    }
}
