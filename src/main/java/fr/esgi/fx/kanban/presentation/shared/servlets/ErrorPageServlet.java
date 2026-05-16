package fr.esgi.fx.kanban.presentation.shared.servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

@WebServlet(name = "ErrorPageServlet", value= "/error")
public class ErrorPageServlet extends BaseHtmlServlet {
    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        Integer status = (Integer) req.getAttribute("jakarta.servlet.error.status_code");
        String message = (String) req.getAttribute("jakarta.servlet.error.message");
        Throwable exception = (Throwable) req.getAttribute("jakarta.servlet.error.exception");

        if (status == null) status = 500;
        
        String title = "Une erreur est survenue";
        String defaultMessage = "Une erreur inattendue s'est produite.";

        if (status == 404) {
            title = "Page introuvable";
            defaultMessage = "La page que vous recherchez n'existe pas.";
        } else if (status >= 500) {
            title = "Erreur interne";
        }

        render(req, resp, "error", Map.of(
                "status",  status,
                "title",   title,
                "message", message != null && !message.isEmpty() ? message : defaultMessage
        ));
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        handleGet(req, resp);
    }
}