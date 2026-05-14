package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommandHandler;
import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.domain.user.exceptions.EmailException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.exceptions.UserNameException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.requests.UserUpdateInfosRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;

@WebServlet(name = "UserUpdateInfosServlet", value = "/api/user/update-infos")
public class UserUpdateInfosServlet extends BaseApiServlet {
    UserUpdateInfosCommandHandler userUpdateInfosCommandHandler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        userUpdateInfosCommandHandler = (UserUpdateInfosCommandHandler)
                getServletContext().getAttribute(UserUpdateInfosCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        System.out.println("coucou");
        UserSummary user = getConnectedUser(req);

        UserUpdateInfosRequest request = parseBody(req, UserUpdateInfosRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) {
            throw new RequestValidationException(errors);
        }

        UserSummary updatedUser = userUpdateInfosCommandHandler.handle(request.toCommand(user.id()));
        sessionStore(req).save(updatedUser);

        sendSuccess(resp, 204);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case RequestValidationException ex
                    -> super.handleException(resp, e);
            case UserException.NotFound ex
                    -> sendError(resp, 404, ex.getMessage());
            case UserException.UserNameAlreadyTaken ex
                    -> sendError(resp, 409, ex.getMessage());
            case UserException.EmailAlreadyTaken ex
                    -> sendError(resp, 409, ex.getMessage());
            default
                    -> super.handleException(resp, e);
        }
    }
}
