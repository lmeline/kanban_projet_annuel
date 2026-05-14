package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userlogin.UserLoginCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.requests.UserLoginRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;

@WebServlet(name = "UserLoginServlet", value = "/api/auth/login")
public class UserLoginServlet extends BaseApiServlet {
    private UserLoginCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (UserLoginCommandHandler)
                getServletContext().getAttribute(UserLoginCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserLoginRequest request = parseBody(req, UserLoginRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) {
            throw new RequestValidationException(errors);
        }

        UserSummary user = handler.handle(request.toCommand());

        SessionStore sessionStore = new HttpSessionStore(req);
        sessionStore.save(user);

        sendJson(resp, Map.of("redirectUrl", "/"));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        switch (e) {
            case RequestValidationException ex
                -> super.handleException(resp, e);
            case UserException.NotFound ex
                -> sendError(resp, 404, ex.getMessage());
            case UserException.InvalidCredentials ex
                -> sendError(resp, 403, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
