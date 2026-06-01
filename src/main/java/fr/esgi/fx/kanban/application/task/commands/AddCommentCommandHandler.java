package fr.esgi.fx.kanban.application.task.commands;

import fr.esgi.fx.kanban.application.shared.commands.ResultingCommandHandler;
import fr.esgi.fx.kanban.domain.task.Task;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.ports.TaskRepository;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;

/**
 * Command handler responsible for adding a comment to a task.
 *
 * <p>Any authenticated user can comment, regardless of board membership — this is
 * intentional and removes the {@link fr.esgi.fx.kanban.application.task.ports.BoardMembershipChecker}
 * dependency that other Task command handlers carry.</p>
 */
public final class AddCommentCommandHandler implements ResultingCommandHandler<AddCommentCommand, CommentId> {

    private final TaskRepository taskRepository;

    public AddCommentCommandHandler(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * @return The identity of the freshly created comment.
     */
    @Override
    public CommentId handle(AddCommentCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskException.NotFound(command.taskId()));

        CommentId commentId = task.addComment(command.authorId(), command.content());

        taskRepository.save(task);

        return commentId;
    }
}
