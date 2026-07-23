package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.RemoveColumnCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.presentation.board.requests.RemoveColumnRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "RemoveColumnServlet", value = "/api/boards/remove-column")
public class RemoveColumnServlet extends BaseApiServlet {
    private RemoveColumnCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RemoveColumnCommandHandler)
                getServletContext().getAttribute(RemoveColumnCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        RemoveColumnRequest request = parseBody(req, RemoveColumnRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.NO_CONTENT);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex              -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.Unauthorized ex          -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case BoardException.ColumnNotFound ex        -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.ColumnHasDependencies ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            case BoardException.LastColumnProtected ex   -> sendError(resp, UNPROCESSABLE_ENTITY, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
