package fr.esgi.fx.kanban.presentation.shared.servlets;
import java.io.*;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet(name = "homePageServlet", value = "/home")
public class HomePageServlet extends BaseHtmlServlet {

    public void handleGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        render(request, response, "dashboard", Map.of(
                "boards", List.of()
        ));
    }

    public void destroy() {
    }

    @Override
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        super.handleException(req, resp, e);
    }
}