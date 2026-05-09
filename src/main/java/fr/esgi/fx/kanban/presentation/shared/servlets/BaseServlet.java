package fr.esgi.fx.kanban.presentation.shared.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.Map;

public abstract class BaseServlet extends HttpServlet {

    protected TemplateEngine templateEngine;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        templateEngine = (TemplateEngine) config.getServletContext().getAttribute("templateEngine");
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String template, Map<String, Object> model) {
        try {
            resp.setContentType("text/html;charset=UTF-8");
            resp.setCharacterEncoding("UTF-8");
            IWebExchange webExchange = JakartaServletWebApplication
                    .buildApplication(getServletContext())
                    .buildExchange(req, resp);
            WebContext context = new WebContext(webExchange);
            model.forEach(context::setVariable);
            templateEngine.process(template, context, resp.getWriter());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String template) {
        render(req, resp, template, Map.of());
    }

    protected void redirect(HttpServletResponse resp, String url) {
        try {
            resp.sendRedirect(url);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        resp.setStatus(500);
        render(req, resp, "error", Map.of("message", e.getMessage() != null ? e.getMessage() : "Erreur interne"));
    }
}
