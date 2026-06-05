package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.commands.EditCommentCommandHandler;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.task.requests.EditCommentRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

@WebServlet(name = "EditCommentServlet", value = "/api/tasks/edit-comment")
public class EditCommentServlet extends BaseApiServlet {
    private EditCommentCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (EditCommentCommandHandler)
                getServletContext().getAttribute(EditCommentCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        EditCommentRequest request = parseBody(req, EditCommentRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.NO_CONTENT);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.NotFound ex         -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case TaskException.CommentNotFound ex  -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case TaskException.NotCommentAuthor ex -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
