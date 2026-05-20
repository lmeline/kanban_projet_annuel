package fr.esgi.fx.kanban.presentation.shared.servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Renders the dashboard shell. The actual list of boards is fetched lazily
 * by the client via {@code GET /api/user-boards}.
 */
@WebServlet(name = "homePageServlet", value = "/home")
public class HomePageServlet extends BaseHtmlServlet {

    @Override
    public void handleGet(HttpServletRequest request, HttpServletResponse response) {
        render(request, response, "dashboard");
    }
}
