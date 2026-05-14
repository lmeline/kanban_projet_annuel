package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "UserLogoutServlet", value = "/auth/logout")
public class UserLogoutServlet extends BaseHtmlServlet {

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        System.out.println("logout servlet init");
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) {
        System.out.println("check");
        sessionStore(req).invalidate();
        redirect(resp, req.getContextPath() + "/auth");
    }
}
