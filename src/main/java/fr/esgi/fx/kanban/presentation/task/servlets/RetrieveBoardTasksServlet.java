package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.queries.RetrieveBoardTasksQueryHandler;
import fr.esgi.fx.kanban.application.task.readmodels.TaskSummary;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.RetrieveBoardTasksRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.List;
import java.util.Map;

@WebServlet(name = "RetrieveBoardTasksServlet", value = "/api/tasks/retrieve-board-tasks")
public class RetrieveBoardTasksServlet extends BaseApiServlet {
    private RetrieveBoardTasksQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveBoardTasksQueryHandler)
                getServletContext().getAttribute(RetrieveBoardTasksQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {

        RetrieveBoardTasksRequest request = new RetrieveBoardTasksRequest(req.getParameter("boardId"));

        var errors = request.validate();

        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        List<TaskSummary> tasks = handler.handle(request.toQuery());

        sendSuccess(resp, Status.OK, Map.of("tasks", tasks));
    }
}
