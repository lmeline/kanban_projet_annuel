package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for removing a comment from a task.
 *
 * <p>Same policy as {@link AddCommentCommandHandler} and
 * {@link EditCommentCommandHandler}: no board membership check. The authorship
 * rule (only the original author may remove) is enforced inside
 * {@link Task#removeComment}.</p>
 */
public final class RemoveCommentCommandHandler implements CommandHandler<RemoveCommentCommand> {

    private final TaskRepository taskRepository;

    public RemoveCommentCommandHandler(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void handle(RemoveCommentCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        task.removeComment(command.commentId(), command.authorId());

        taskRepository.save(task);
    }
}
