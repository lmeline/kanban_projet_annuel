package fr.esgi.fx.kanban.presentation.user.servlets;
import fr.esgi.fx.kanban.application.user.queries.SearchUsersQueryHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.requests.SearchUsersRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.List;
import java.util.Map;

@WebServlet(name = "SearchUserServlet", value = "/api/users/search")
public class SearchUsersServlet extends BaseApiServlet {
    private SearchUsersQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (SearchUsersQueryHandler) getServletContext().getAttribute(SearchUsersQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        SearchUsersRequest request = new SearchUsersRequest(
                req.getParameter("query"),
                req.getParameter("boardId")
        );
        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        List<UserReadModel> users = handler.handle(request.toQuery());
        sendSuccess(resp, Status.OK, Map.of("users", users));
    }
}
