package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.application.task.queries.RetrieveUserTasksQueryHandler;
import fr.esgi.fx.kanban.application.task.readmodels.AssignedTaskSummary;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.RetrieveUserTasksRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "RetrieveUserTasksServlet", value = "/api/user-tasks")
public class RetrieveUserTasksServlet extends BaseApiServlet {

    private RetrieveUserTasksQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveUserTasksQueryHandler)
                getServletContext().getAttribute(RetrieveUserTasksQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        RetrieveUserTasksRequest request = new RetrieveUserTasksRequest(
                queryInt(req, "page"),
                queryInt(req, "size")
        );

        Paginator<AssignedTaskSummary> result = handler.handle(request.toQuery(getConnectedUser(req).id()));

        sendSuccess(resp, Status.OK, result);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case QueryParameterException ex -> sendError(resp, Status.BAD_REQUEST, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
