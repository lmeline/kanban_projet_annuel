package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.UserDeleteAccountCommand;
import fr.esgi.fx.kanban.application.user.commands.UserDeleteAccountCommandHandler;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "UserDeleteAccountServlet", value = "/user/delete-account")
public class UserDeleteAccountServlet extends BaseHtmlServlet {
    private UserDeleteAccountCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UserDeleteAccountCommandHandler)
                getServletContext().getAttribute(UserDeleteAccountCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) {
        UserDeleteAccountCommand command = new UserDeleteAccountCommand(UserId.fromString(getConnectedUser(req).id()));
        handler.handle(command);

        SessionStore sessionStore = new HttpSessionStore(req);
        sessionStore.invalidate();

        redirect(resp, req.getContextPath() + "/auth?tab=register");
    }

    @Override
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case UserException.NotFound ex -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case UserException.OwnsBoards ignored ->
                    redirect(resp, req.getContextPath() + "/user/account?error=owns-boards");
            default -> super.handleException(req, resp, e);
        }
    }
}
