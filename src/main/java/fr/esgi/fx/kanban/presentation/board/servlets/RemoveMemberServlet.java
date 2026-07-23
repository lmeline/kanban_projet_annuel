package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.RemoveMemberCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.presentation.board.requests.RemoveMemberRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "RemoveMemberServlet", value = "/api/boards/remove-member")
public class RemoveMemberServlet extends BaseApiServlet {
    private RemoveMemberCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RemoveMemberCommandHandler)
                getServletContext().getAttribute(RemoveMemberCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        RemoveMemberRequest request = parseBody(req, RemoveMemberRequest.class);

        var errors = request.validate();

        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.NO_CONTENT);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex       -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.MemberNotFound ex -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.Unauthorized ex   -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case BoardException.OwnerProtected ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
