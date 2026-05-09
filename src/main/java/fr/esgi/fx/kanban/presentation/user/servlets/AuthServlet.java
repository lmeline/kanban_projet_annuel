package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.presentation.shared.servlets.BaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "authServlet", value = "/auth")
public class AuthServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        render(req, resp, "auth", Map.of(
                "tab", req.getParameter("tab") != null ? req.getParameter("tab") : "login"
        ));
    }
}
