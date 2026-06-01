package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.ports.TaskIntegrityChecker;
import fr.esgi.fx.kanban.application.task.ports.TaskMovementRecorder;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;
import fr.esgi.fx.kanban.domain.task.valueobjects.Position;

/**
 * Command handler responsible for moving a task to a (possibly different) column
 * at a fractional position.
 *
 * <p>Authorisation: the author must be a member of the board.<br>
 * Integrity: if the destination column changes, it must belong to the same board.<br>
 * History: when the column actually changes, a transition is recorded via
 * {@link TaskMovementRecorder}.</p>
 *
 * <p>The save and the history record are <em>not</em> wrapped in a single transaction:
 * a crash strictly between the two commits would leave a missing audit row, which is
 * an acceptable trade-off for this domain (no business invariant depends on the
 * exhaustiveness of the history).</p>
 */
public final class MoveTaskCommandHandler implements CommandHandler<MoveTaskCommand> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;
    private final TaskIntegrityChecker integrityChecker;
    private final TaskMovementRecorder movementRecorder;

    public MoveTaskCommandHandler(
            TaskRepository taskRepository,
            BoardMembershipChecker membershipChecker,
            TaskIntegrityChecker integrityChecker,
            TaskMovementRecorder movementRecorder
    ) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
        this.integrityChecker = integrityChecker;
        this.movementRecorder = movementRecorder;
    }

    @Override
    public void handle(MoveTaskCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        if (!membershipChecker.isMember(command.authorId(), task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        ColumnId previousColumnId = task.columnId();
        boolean columnChanged = !previousColumnId.equals(command.targetColumnId());

        if (columnChanged
                && !integrityChecker.hasValidIntegrity(task.boardId(), command.targetColumnId(), task.taskTypeId())) {
            throw new TaskException.IntegrityViolation(task.boardId());
        }

        Position newPosition = taskRepository.positionBetween(
                command.targetColumnId(),
                command.beforeTaskId(),
                command.afterTaskId()
        );

        task.moveTo(command.targetColumnId(), newPosition);

        taskRepository.save(task);

        if (columnChanged) {
            movementRecorder.record(task.id(), previousColumnId, command.targetColumnId(), command.authorId());
        }
    }
}
