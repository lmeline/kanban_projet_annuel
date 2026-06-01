package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.CommandHandler;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;

/**
 * Command handler responsible for editing an existing comment.
 *
 * <p>No board membership check: same policy as {@link AddCommentCommandHandler}.
 * The authorship rule (only the original author may edit) is enforced inside the
 * {@link fr.esgi.fx.kanban.domain.task.Comment} entity.</p>
 */
public final class EditCommentCommandHandler implements CommandHandler<EditCommentCommand> {

    private final TaskRepository taskRepository;

    public EditCommentCommandHandler(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void handle(EditCommentCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        task.updateComment(command.commentId(), command.authorId(), command.newContent());

        taskRepository.save(task);
    }
}
