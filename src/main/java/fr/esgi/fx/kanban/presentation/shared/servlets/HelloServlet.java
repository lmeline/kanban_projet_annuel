package fr.esgi.fx.kanban.presentation.shared.servlets;
import java.io.*;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
@WebServlet(name = "helloServlet", value = {"/index", "/"})
public class HelloServlet extends BaseHtmlServlet {

    public void handleGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        System.out.println("coucou");
        render(request, response, "dashboard", Map.of(
                "connectedUser", request.getAttribute("connectedUser"),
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