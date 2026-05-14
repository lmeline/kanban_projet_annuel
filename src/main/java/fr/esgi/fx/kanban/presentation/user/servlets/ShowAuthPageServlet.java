package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "ShowAuthPageServlet", value = "/auth")
public class ShowAuthPageServlet extends BaseHtmlServlet {

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        render(req, resp, "auth", Map.of(
                "tab", req.getParameter("tab") != null ? req.getParameter("tab") : "login"
        ));
    }
}
