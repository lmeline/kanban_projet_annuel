package fr.esgi.fx.kanban.presentation.user.servlets;

import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ShowForgotPasswordPageServlet", value = "/forgot-password")
public class ShowForgotPasswordPageServlet extends BaseHtmlServlet {

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        render(req, resp, "forgot-password");
    }
}
