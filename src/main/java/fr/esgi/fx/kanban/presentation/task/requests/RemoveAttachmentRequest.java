package fr.esgi.fx.kanban.presentation.task.requests;

import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record RemoveAttachmentRequest(
        String taskId,
        String attachmentId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { TaskId.fromString(taskId); }
        catch (IdentifierException e) { errors.put("taskId", e.getMessage()); }
        try { AttachmentId.fromString(attachmentId); }
        catch (IdentifierException e) { errors.put("attachmentId", e.getMessage()); }

        return errors;
    }

    public UserId authorId(String connectedUserId) {
        return UserId.fromString(connectedUserId);
    }

    public TaskId taskIdVo() { return TaskId.fromString(taskId); }
    public AttachmentId attachmentIdVo() { return AttachmentId.fromString(attachmentId); }
}
