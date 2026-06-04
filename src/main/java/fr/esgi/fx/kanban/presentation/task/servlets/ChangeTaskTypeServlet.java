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

        resp.setStatus(204);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.NotFound ex           -> sendError(resp, 404, ex.getMessage());
            case TaskException.Unauthorized ex       -> sendError(resp, 403, ex.getMessage());
            case TaskException.IntegrityViolation ex -> sendError(resp, 422, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
