package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.UserChangePasswordCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.requests.UserChangePasswordRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;

@WebServlet(name = "UserChangePasswordServlet", value = "/api/user/change-password")
public class UserChangePasswordServlet extends BaseApiServlet {
    UserChangePasswordCommandHandler handler;
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UserChangePasswordCommandHandler)
                getServletContext().getAttribute(UserChangePasswordCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            UserReadModel user = getConnectedUser(req);

            UserChangePasswordRequest request = parseBody(req, UserChangePasswordRequest.class);

            var errors = request.validate();
            if (!errors.isEmpty()) {
                throw new RequestValidationException(errors);
            }

            handler.handle(request.toCommand(user.id()));

            resp.setStatus(204);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        if (e instanceof RequestValidationException) {
            super.handleException(resp, e);
        } else if (e instanceof UserException.InvalidCredentials) {
            sendError(resp, 401, e.getMessage());
        } else if (e instanceof UserException.IdenticalPassword) {
            sendError(resp, 400, e.getMessage());
        } else if (e instanceof UserException.NotFound) {
            sendError(resp, 404, e.getMessage());
        } else {
            super.handleException(resp, e);
        }
    }
}
