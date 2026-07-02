package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.UpdateBoardInfosCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.presentation.board.requests.UpdateBoardInfosRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "UpdateBoardInfosServlet", value = "/api/boards/update-infos")
public class UpdateBoardInfosServlet extends BaseApiServlet {
    private UpdateBoardInfosCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UpdateBoardInfosCommandHandler)
                getServletContext().getAttribute(UpdateBoardInfosCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) {
        UpdateBoardInfosRequest request = parseBody(req, UpdateBoardInfosRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        handler.handle(request.toCommand(getConnectedUser(req).id()));
        sendSuccess(resp, Status.NO_CONTENT);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex     -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.Unauthorized ex -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
