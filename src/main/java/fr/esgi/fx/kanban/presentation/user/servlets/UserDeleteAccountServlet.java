package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userdeleteaccount.UserDeleteAccountCommand;
import fr.esgi.fx.kanban.application.user.commands.userdeleteaccount.UserDeleteAccountCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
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

import java.io.IOException;

@WebServlet(name = "UserDeleteAccountServlet", value = "/user/delete-account")
public class UserDeleteAccountServlet extends BaseHtmlServlet {
    UserDeleteAccountCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UserDeleteAccountCommandHandler)
                getServletContext().getAttribute(UserDeleteAccountCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) {
        UserSummary user = getConnectedUser(req);

        UserDeleteAccountCommand command = new UserDeleteAccountCommand(UserId.fromLong(user.id()));
        handler.handle(command);

        SessionStore sessionStore = new HttpSessionStore(req);
        sessionStore.invalidate();

        redirect(resp, req.getContextPath() + "/auth?tab=register");
    }

    @Override
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch(e) {
            case UserException.NotFound ex
                    -> renderError(req, resp, 404, "La ressource na pas été trouvée", ex.getMessage());
            default -> super.handleException(req, resp, e);
        }
    }
}
