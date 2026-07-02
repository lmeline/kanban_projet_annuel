package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for changing the priority of an existing task.
 * Authorisation: the author must be a member of the board owning the task.
 */
public final class ChangePriorityCommandHandler implements CommandHandler<ChangePriorityCommand> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;

    public ChangePriorityCommandHandler(TaskRepository taskRepository, BoardMembershipChecker membershipChecker) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
    }

    @Override
    public void handle(ChangePriorityCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        if (!membershipChecker.isMember(command.authorId(), task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        task.changePriority(command.newPriority());

        taskRepository.save(task);
    }
}
