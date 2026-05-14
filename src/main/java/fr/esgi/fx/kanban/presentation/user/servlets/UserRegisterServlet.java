package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommandHandler;
import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.exceptions.UserValidationException;
import fr.esgi.fx.kanban.presentation.user.requests.UserRegisterRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "UserRegisterServlet", value = "/api/auth/register")
public class UserRegisterServlet extends BaseApiServlet {
    private UserRegisterCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UserRegisterCommandHandler)
                getServletContext().getAttribute(UserRegisterCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserRegisterRequest request = parseBody(req, UserRegisterRequest.class);
        handler.handle(request.toCommand());
        sendJson(resp, Map.of("redirectUrl", "/auth?tab=login"));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case UserValidationException.PasswordConfirmationDoesNotMatch ex
                    -> sendError(resp, 400, ex.getMessage());
            case PasswordException ex
                    -> sendError(resp, 400, ex.getMessage());
            case UserNameException ex
                    -> sendError(resp, 400, ex.getMessage());
            case EmailException ex
                    -> sendError(resp, 400, ex.getMessage());
            case UserException.EmailAlreadyTaken ex
                    -> sendError(resp, 409, ex.getMessage());
            case UserException.UserNameAlreadyTaken ex
                    -> sendError(resp, 409, ex.getMessage());
            default
                    -> super.handleException(resp, e);
        }
    }
}
