package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.commands.AddMemberCommandHandler;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.board.requests.AddMemberRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "AddMemberServlet", value = "/api/boards/add-member")
public class AddMemberServlet extends BaseApiServlet {
    private AddMemberCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (AddMemberCommandHandler)
                getServletContext().getAttribute(AddMemberCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        AddMemberRequest request = parseBody(req, AddMemberRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        UserId createdMemberId = handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.CREATED, Map.of("memberId", createdMemberId.toString()));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case BoardException.NotFound ex             -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case BoardException.Unauthorized ex         -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case BoardException.MemberAlreadyPresent ex -> sendError(resp, Status.CONFLICT, ex.getMessage());
            case BoardException.UnknownUser ex          -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
