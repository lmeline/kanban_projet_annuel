package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.queries.RetrieveTaskQuery;
import fr.esgi.fx.kanban.application.task.queries.RetrieveTaskQueryHandler;
import fr.esgi.fx.kanban.application.task.readmodels.TaskReadModel;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "RetrieveTaskServlet", value = "/api/task/*")
public class RetrieveTaskServlet extends BaseApiServlet {
    private RetrieveTaskQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveTaskQueryHandler)
                getServletContext().getAttribute(RetrieveTaskQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TaskReadModel task = handler.handle(new RetrieveTaskQuery(
                TaskId.fromString(pathString(req, 0))
        ));

        sendSuccess(resp, Status.OK, Map.of("task", task));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case IdentifierException ignored -> sendError(resp, Status.NOT_FOUND);
            case TaskException.NotFound ignored -> sendError(resp, Status.NOT_FOUND);
            default -> super.handleException(resp, e);
        }
    }
}
