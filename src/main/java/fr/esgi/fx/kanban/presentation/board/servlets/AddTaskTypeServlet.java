package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.AddTaskTypeCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.presentation.board.requests.AddTaskTypeRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "AddTaskTypeInfosServlet", value = "/api/boards/add-task-type")
public class AddTaskTypeServlet extends BaseApiServlet {
    private AddTaskTypeCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (AddTaskTypeCommandHandler)
                getServletContext().getAttribute(AddTaskTypeCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        AddTaskTypeRequest request = parseBody(req, AddTaskTypeRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        TaskTypeId createdTaskTypeId = handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.CREATED, Map.of("taskTypeId", createdTaskTypeId.toString()));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex                  -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.Unauthorized ex              -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case BoardException.TaskTypeLabelAlreadyTaken ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            case BoardException.TaskTypeColorAlreadyTaken ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
