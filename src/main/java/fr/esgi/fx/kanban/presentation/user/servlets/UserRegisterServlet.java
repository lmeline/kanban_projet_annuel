package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommandHandler;
import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.PasswordException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.requests.UserRegisterRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Servlet handling user registration via the API.
 * Accepts registration data in JSON format and delegates to UserRegisterCommandHandler.
 */
@WebServlet(name = "UserRegisterServlet", value = "/api/auth/register")
public class UserRegisterServlet extends BaseApiServlet {
    private UserRegisterCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UserRegisterCommandHandler)
                getServletContext().getAttribute(UserRegisterCommandHandler.class.getSimpleName());
    }

    /**
     * Handles POST requests for user registration.
     * Performs input validation before executing the command.
     */
    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserRegisterRequest request = parseBody(req, UserRegisterRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) {
            throw new RequestValidationException(errors);
        }

        handler.handle(request.toCommand());
        sendJson(resp, Map.of("redirectUrl", "/auth?tab=login"));
    }

    /**
     * Maps registration-specific exceptions (like duplicate email) to HTTP status codes.
     */
    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case RequestValidationException ex
                    -> super.handleException(resp, e);
            case UserException.EmailAlreadyTaken ex
                    -> sendError(resp, 409, ex.getMessage());
            case UserException.UserNameAlreadyTaken ex
                    -> sendError(resp, 409, ex.getMessage());
            default
                    -> super.handleException(resp, e);
        }
    }
}
