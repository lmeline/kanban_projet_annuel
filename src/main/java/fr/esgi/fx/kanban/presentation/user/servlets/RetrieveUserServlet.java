package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.queries.retrieveuser.RetrieveUserQuery;
import fr.esgi.fx.kanban.application.user.queries.retrieveuser.RetrieveUserQueryHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

@WebServlet(name = "RetrieveUserServlet", value = "/user/account")
public class RetrieveUserServlet extends BaseHtmlServlet {
    RetrieveUserQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveUserQueryHandler)
                getServletContext().getAttribute(RetrieveUserQueryHandler.class.getSimpleName());
        System.out.println("RetrieveUserServlet init - handler=" + handler + " templateEngine=" + templateEngine);
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        System.out.println("coucou");
        UserSummary user = getConnectedUser(req);

        RetrieveUserQuery query = new RetrieveUserQuery(UserId.fromLong(user.id()));

        UserReadModel userReadModel = handler.handle(query);

        render(req, resp, "infos", Map.of("user", userReadModel));
    }

    @Override
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        switch (e) {
            case UserException.NotFound ex
                    -> renderError(req, resp, 404, "La ressource na pas été trouvée", ex.getMessage());
            default -> super.handleException(req, resp, e);
        }
    }
}
