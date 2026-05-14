package fr.esgi.fx.kanban.presentation.shared.servlets;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    protected SessionStore sessionStore(HttpServletRequest request) {
        return new HttpSessionStore(request);
    }

    protected UserSummary getConnectedUser(HttpServletRequest request) {
        return (UserSummary) request.getAttribute("connectedUser");
    }

    protected void redirect(HttpServletResponse resp, String url) {
        try {
            resp.sendRedirect(url);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
