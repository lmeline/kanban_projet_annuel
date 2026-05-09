package fr.esgi.fx.kanban.presentation.user.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.fx.kanban.application.user.ports.SessionManager;
import fr.esgi.fx.kanban.infrastructure.user.adapters.HttpSessionManager;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;

@WebServlet(name = "logoutServlet", value = "/logout")
public class UserLogoutServlet extends BaseServlet {

    private TemplateEngine templateEngine;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void init() {
        templateEngine = (TemplateEngine) getServletContext().getAttribute("templateEngine");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionManager sessionManager = new HttpSessionManager(req.getSession(true));
        sessionManager.invalidateSession();
        redirect(resp, req.getContextPath() + "/auth");
    }
}
