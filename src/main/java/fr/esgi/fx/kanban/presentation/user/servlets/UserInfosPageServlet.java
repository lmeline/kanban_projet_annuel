package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.queries.RetrieveUserQuery;
import fr.esgi.fx.kanban.application.user.queries.RetrieveUserQueryHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "RetrieveUserServlet", value = "/user/account")
public class UserInfosPageServlet extends BaseHtmlServlet {
    private RetrieveUserQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveUserQueryHandler)
                getServletContext().getAttribute(RetrieveUserQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        RetrieveUserQuery query = new RetrieveUserQuery(UserId.fromString(getConnectedUser(req).id()));

        UserReadModel userReadModel = handler.handle(query);

        render(req, resp, "infos", Map.of("user", userReadModel));
    }

    @Override
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        switch (e) {
            case UserException.NotFound ex -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            default -> super.handleException(req, resp, e);
        }
    }
}
