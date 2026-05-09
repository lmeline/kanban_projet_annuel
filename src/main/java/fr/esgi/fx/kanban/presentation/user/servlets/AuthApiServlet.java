package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.application.user.commands.userlogin.UserLoginCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommandHandler;
import fr.esgi.fx.kanban.application.user.ports.SessionManager;
import fr.esgi.fx.kanban.application.user.readmodels.SessionUser;
import fr.esgi.fx.kanban.application.user.readmodels.UserReadModel;
import fr.esgi.fx.kanban.domain.user.exceptions.UserException;
import fr.esgi.fx.kanban.domain.user.ports.UserRepository;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.infrastructure.user.adapters.HttpSessionManager;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import fr.esgi.fx.kanban.presentation.user.requests.UserLoginRequest;
import fr.esgi.fx.kanban.presentation.user.requests.UserRegisterRequest;
import fr.esgi.fx.kanban.presentation.user.requests.UserUpdateInfosRequest;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "loginServlet", value = "/api/auth/*")
public class AuthApiServlet extends BaseApiServlet {
    private UserLoginCommandHandler userLoginCommandHandler;
    private UserRegisterCommandHandler userRegisterCommandHandler;
    private UserUpdateInfosCommandHandler userUpdateInfosCommandHandler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        userLoginCommandHandler = (UserLoginCommandHandler) getServletContext().getAttribute(UserLoginCommandHandler.class.getSimpleName());
        userRegisterCommandHandler = (UserRegisterCommandHandler) getServletContext().getAttribute(UserRegisterCommandHandler.class.getSimpleName());
        userUpdateInfosCommandHandler = (UserUpdateInfosCommandHandler) getServletContext().getAttribute(UserUpdateInfosCommandHandler.class.getSimpleName());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String[] parts = getPathParts(req);
            if (parts.length == 0) {
                sendError(resp, 400, "Action manquante");
                return;
            }
            switch (parts[0]) {
                case "login" -> login(req, resp);
                case "register" -> register(req, resp);
                case "update-infos" -> updateInfos(req, resp);
                default -> sendError(resp, 404, "Action inconnue : " + parts[0]);
            }
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserLoginRequest request = parseBody(req, UserLoginRequest.class);

        SessionUser user = userLoginCommandHandler.handle(request.toCommand());

        HttpSessionManager sessionManager = new HttpSessionManager(req.getSession(true));
        sessionManager.createSession(user);
        sendJson(resp, Map.of("redirectUrl", "/"));
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserRegisterRequest request = parseBody(req, UserRegisterRequest.class);
        userRegisterCommandHandler.handle(request.toCommand());
        sendJson(resp, Map.of("redirectUrl", "/dashboard"));
    }

    private void updateInfos(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserUpdateInfosRequest request = parseBody(req, UserUpdateInfosRequest.class);
        userUpdateInfosCommandHandler.handle(request.toCommand());
        resp.setStatus(204);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case UserException.InvalidCredentials ex -> sendError(resp, 401, ex.getMessage());
            case UserException.EmailAlreadyTaken ex -> sendError(resp, 409, ex.getMessage());
            case UserException.UserNameAlreadyTaken ex -> sendError(resp, 409, ex.getMessage());
            case UserException.InvalidEmailFormat ex -> sendError(resp, 400, ex.getMessage());
            default -> super.handleException(resp, e);
        }
    }
}
