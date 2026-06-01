package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for deleting an existing task.
 * Authorisation: the author must be a member of the board owning the task.
 *
 * <p>The cascade configured on the underlying foreign keys removes the related
 * comments, attachments and column transitions in a single statement.</p>
 */
public final class DeleteTaskCommandHandler implements CommandHandler<DeleteTaskCommand> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;

    public DeleteTaskCommandHandler(TaskRepository taskRepository, BoardMembershipChecker membershipChecker) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
    }

    @Override
    public void handle(DeleteTaskCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        if (!membershipChecker.isMember(command.authorId(), task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        taskRepository.delete(task.id());
    }
}
