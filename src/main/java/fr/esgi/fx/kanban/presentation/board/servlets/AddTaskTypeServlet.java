package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.AddTaskTypeCommandHandler;
import fr.esgi.fx.kanban.application.board.queries.RetrieveBoardQueryHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.presentation.board.requests.AddTaskTypeRequest;
import fr.esgi.fx.kanban.presentation.board.requests.RetrieveUserBoardsRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

        resp.setStatus(201);
        sendJson(resp, Map.of(
                "taskTypeId", String.valueOf(createdTaskTypeId.toLong())
        ));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex -> sendError(resp, 404, ex.getMessage());
            case BoardException.Unauthorized ex -> sendError(resp, 403, ex.getMessage());
            case BoardException.TaskTypeLabelAlreadyTaken ex -> sendError(resp, 409, ex.getMessage());
            case BoardException.TaskTypeColorAlreadyTaken ex -> sendError(resp, 409, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
