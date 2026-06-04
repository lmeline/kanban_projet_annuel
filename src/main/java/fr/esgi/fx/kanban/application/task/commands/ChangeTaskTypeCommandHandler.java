package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.application.task.ports.TaskIntegrityChecker;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for changing the task type of an existing task.
 * Authorisation: the author must be a member of the board.
 * Integrity: the new task type must belong to the same board as the task.
 */
public final class ChangeTaskTypeCommandHandler implements CommandHandler<ChangeTaskTypeCommand> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;
    private final TaskIntegrityChecker integrityChecker;

    public ChangeTaskTypeCommandHandler(
            TaskRepository taskRepository,
            BoardMembershipChecker membershipChecker,
            TaskIntegrityChecker integrityChecker
    ) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
        this.integrityChecker = integrityChecker;
    }

    @Override
    public void handle(ChangeTaskTypeCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        if (!membershipChecker.isMember(command.authorId(), task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        if (!integrityChecker.hasValidIntegrity(task.boardId(), task.columnId(), command.newTaskTypeId())) {
            throw new TaskException.IntegrityViolation(task.boardId());
        }

        task.changeTaskType(command.newTaskTypeId());

        taskRepository.save(task);
    }
}
