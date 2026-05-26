package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.ChangeMemberRoleCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.presentation.board.requests.ChangeMemberRoleRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ChangeMemberRoleServlet", value = "/api/boards/change-member-role")
public class ChangeMemberRoleServlet extends BaseApiServlet {
    private ChangeMemberRoleCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (ChangeMemberRoleCommandHandler)
                getServletContext().getAttribute(ChangeMemberRoleCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        ChangeMemberRoleRequest request = parseBody(req, ChangeMemberRoleRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, 204);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch(e) {
            case BoardException.NotFound ex -> sendError(resp, 404, ex.getMessage());
            case BoardException.Unauthorized ex -> sendError(resp, 403, ex.getMessage());
            case BoardException.OwnerProtected ex -> sendError(resp, 409, ex.getMessage());
            case BoardException.OwnerAssignmentForbidden ex -> sendError(resp, 409, ex.getMessage());
            case BoardException.MemberNotFound ex -> sendError(resp, 404, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
