package fr.esgi.fx.kanban.presentation.shared.servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "RootServlet", value = "/")
public class RootServlet extends BaseHtmlServlet {
    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (path.equals("/")) {
            redirect(resp, req.getContextPath() + "/home");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
