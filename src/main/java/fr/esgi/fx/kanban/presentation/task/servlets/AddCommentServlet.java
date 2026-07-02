package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.commands.AddCommentCommandHandler;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.CommentId;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.AddCommentRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "AddCommentServlet", value = "/api/tasks/add-comment")
public class AddCommentServlet extends BaseApiServlet {
    private AddCommentCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (AddCommentCommandHandler)
                getServletContext().getAttribute(AddCommentCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        AddCommentRequest request = parseBody(req, AddCommentRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        CommentId createdCommentId = handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.CREATED, Map.of("commentId", createdCommentId.toString()));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.NotFound ex -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
