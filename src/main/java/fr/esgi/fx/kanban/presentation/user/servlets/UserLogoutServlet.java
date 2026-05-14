package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "UserLogoutServlet", value = "/auth/logout")
public class UserLogoutServlet extends BaseHtmlServlet {

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) {
        sessionStore(req).invalidate();
        redirect(resp, req.getContextPath() + "/auth");
    }
}
