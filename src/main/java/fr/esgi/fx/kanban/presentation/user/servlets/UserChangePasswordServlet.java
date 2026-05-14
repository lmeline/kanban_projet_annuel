package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userchangepassword.UserChangePasswordCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.exceptions.UserValidationException;
import fr.esgi.fx.kanban.presentation.user.requests.UserChangePasswordRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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
            UserSummary user = getConnectedUser(req);

            UserChangePasswordRequest request = parseBody(req, UserChangePasswordRequest.class);

            handler.handle(request.toCommand(user.id()));

            resp.setStatus(204);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case UserValidationException.PasswordConfirmationDoesNotMatch ex
                    -> sendError(resp, 400, ex.getMessage());
            case UserException.InvalidCredentials ex
                    -> sendError(resp, 401, ex.getMessage());
            case PasswordException ex
                    -> sendError(resp, 400, ex.getMessage());
            case UserException.IdenticalPassword ex
                    -> sendError(resp, 400, ex.getMessage());
            case UserException.NotFound ex
                    -> sendError(resp, 404, ex.getMessage());
            default
                    -> super.handleException(resp, e);
        }
    }
}
