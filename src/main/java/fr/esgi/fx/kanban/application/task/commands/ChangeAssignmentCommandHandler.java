package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for changing the assignee of a task,
 * or removing the assignment entirely (when {@code assigneeId} is {@code null}).
 *
 * <p>Authorisation: the author must be a member of the board.<br>
 * Integrity: if a new assignee is provided, they must also be a member.</p>
 */
public final class ChangeAssignmentCommandHandler implements CommandHandler<ChangeAssignmentCommand> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;

    public ChangeAssignmentCommandHandler(TaskRepository taskRepository, BoardMembershipChecker membershipChecker) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
    }

    @Override
    public void handle(ChangeAssignmentCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        if (!membershipChecker.isMember(command.authorId(), task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        if (command.assigneeId() == null) {
            task.unassignUser();
        } else {
            if (!membershipChecker.isMember(command.assigneeId(), task.boardId())) {
                throw new TaskException.InvalidUser(command.assigneeId());
            }
            task.assignUser(command.assigneeId());
        }

        taskRepository.save(task);
    }
}
