package fr.esgi.fx.kanban.application.task.readmodels;

import java.util.List;

/**
 * Full projection of a task for the detail view (side panel).
 * Carries everything needed to render the task screen: identity, classification
 * (priority, type, column, assignee), the Markdown content, attachments, comments
 * and the recent column transitions. Sub-collections are themselves projections,
 * not domain entities.
 */
public record TaskReadModel(
        String taskId,
        String title,
        String priority,
        String taskTypeId,
        String assigneeId,
        String columnId,
        String content,
        List<AttachmentReadModel> attachments,
        List<CommentReadModel> comments,
        List<TaskColumnTransitionReadModel> columnTransitions,
        String boardId,
        String lastModifiedAt
) {}
