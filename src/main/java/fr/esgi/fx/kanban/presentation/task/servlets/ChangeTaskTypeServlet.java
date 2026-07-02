package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.commands.ChangeTaskTypeCommandHandler;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.ChangeTaskTypeRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "ChangeTaskTypeServlet", value = "/api/tasks/change-task-type")
public class ChangeTaskTypeServlet extends BaseApiServlet {
    private ChangeTaskTypeCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (ChangeTaskTypeCommandHandler)
                getServletContext().getAttribute(ChangeTaskTypeCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        ChangeTaskTypeRequest request = parseBody(req, ChangeTaskTypeRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.NO_CONTENT);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.NotFound ex           -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case TaskException.Unauthorized ex       -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case TaskException.IntegrityViolation ex -> sendError(resp, UNPROCESSABLE_ENTITY, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
