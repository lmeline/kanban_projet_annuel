package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.ports.SessionManager;
import fr.esgi.fx.kanban.application.user.queries.retrieveuser.RetreiveUserQuery;
import fr.esgi.fx.kanban.application.user.queries.retrieveuser.RetreiveUserQueryHandler;
import fr.esgi.fx.kanban.application.user.readmodels.SessionUser;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.user.adapters.HttpSessionManager;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "userServlet", value = "/user/account")
public class UserServlet extends BaseServlet {
    RetreiveUserQueryHandler retreiveUserQueryHandler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        retreiveUserQueryHandler = (RetreiveUserQueryHandler)
                getServletContext().getAttribute(RetreiveUserQueryHandler.class.getSimpleName());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SessionManager sessionManager = new HttpSessionManager(req.getSession(false));
        SessionUser user = sessionManager.getCurrentUser()
                .orElseThrow();
        RetreiveUserQuery query = new RetreiveUserQuery(new UserId(user.id()));

        UserReadModel userReadModel = retreiveUserQueryHandler.handle(query);

        render(req, resp, "infos", Map.of("user", userReadModel));
    }
}
