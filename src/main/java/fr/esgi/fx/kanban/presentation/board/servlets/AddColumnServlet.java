package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.AddColumnCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.presentation.board.requests.AddColumnRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "AddColumnServlet", value = "/api/boards/add-column")
public class AddColumnServlet extends BaseApiServlet {
    private AddColumnCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (AddColumnCommandHandler)
                getServletContext().getAttribute(AddColumnCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        AddColumnRequest request = parseBody(req, AddColumnRequest.class);

        var errors = request.validate();

        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        ColumnId createdColumnId = handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.CREATED, Map.of("columnId", createdColumnId.toString()));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex                -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.Unauthorized ex            -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case BoardException.MaxColumnReached ex        -> sendError(resp, Status.CONFLICT, ex.getMessage());
            case BoardException.ColumnLabelAlreadyTaken ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            case BoardException.ColumnColorAlreadyTaken ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
