package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.commands.CreateTaskCommandHandler;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.CreateTaskRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

@WebServlet(name = "CreateTaskServlet", value = "/api/tasks/create")
public class CreateTaskServlet extends BaseApiServlet {
    private CreateTaskCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (CreateTaskCommandHandler)
                getServletContext().getAttribute(CreateTaskCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        CreateTaskRequest request = parseBody(req, CreateTaskRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        TaskId createdTaskId = handler.handle(request.toCommand(getConnectedUser(req).id()));

        resp.setStatus(201);
        sendJson(resp, Map.of(
                "taskId", createdTaskId.toString()
        ));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.Unauthorized ex        -> sendError(resp, 403, ex.getMessage());
            case TaskException.IntegrityViolation ex  -> sendError(resp, 422, ex.getMessage());
            case TaskException.InvalidUser ex         -> sendError(resp, 422, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
