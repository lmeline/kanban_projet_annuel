package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for editing the description of an existing task.
 * A {@code null} {@code newContent} clears the description entirely.
 * Authorisation: the author must be a member of the board owning the task.
 */
public final class EditContentCommandHandler implements CommandHandler<EditContentCommand> {

    private final TaskRepository taskRepository;
    private final BoardMembershipChecker membershipChecker;

    public EditContentCommandHandler(TaskRepository taskRepository, BoardMembershipChecker membershipChecker) {
        this.taskRepository = taskRepository;
        this.membershipChecker = membershipChecker;
    }

    @Override
    public void handle(EditContentCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        if (!membershipChecker.isMember(command.authorId(), task.boardId())) {
            throw new TaskException.Unauthorized();
        }

        if (command.newContent() == null) {
            task.clearContent();
        } else {
            task.editContent(command.newContent());
        }

        taskRepository.save(task);
    }
}
