package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.services.AttachmentService;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.RemoveAttachmentRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "RemoveAttachmentServlet", value = "/api/tasks/remove-attachment")
public class RemoveAttachmentServlet extends BaseApiServlet {
    private AttachmentService service;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        service = (AttachmentService)
                getServletContext().getAttribute(AttachmentService.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        RemoveAttachmentRequest request = parseBody(req, RemoveAttachmentRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        service.remove(
                request.authorId(getConnectedUser(req).id()),
                request.taskIdVo(),
                request.attachmentIdVo()
        );

        sendSuccess(resp, Status.NO_CONTENT);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.NotFound ex           -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case TaskException.AttachmentNotFound ex -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case TaskException.Unauthorized ex       -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
