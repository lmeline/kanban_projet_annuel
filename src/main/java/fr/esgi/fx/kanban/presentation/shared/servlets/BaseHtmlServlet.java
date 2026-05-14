package fr.esgi.fx.kanban.presentation.shared.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.Map;

public abstract class BaseHtmlServlet extends BaseServlet {

    protected TemplateEngine templateEngine;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        templateEngine = (TemplateEngine) config.getServletContext().getAttribute("templateEngine");
    }

    @Override
    protected final void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handleGet(req, resp);
        } catch (Exception e) {
            handleException(req, resp, e);
        }
    }

    @Override
    protected final void doPost(HttpServletRequest req, HttpServletResponse resp) {
        System.out.println("test");
        try {
            handlePost(req, resp);
        } catch (Exception e) {
            handleException(req, resp, e);
        }
    }

    @Override
    protected final void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handleDelete(req, resp);
        } catch (Exception e) {
            handleException(req, resp, e);
        }
    }

    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws Exception {}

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

    protected void renderError(HttpServletRequest req, HttpServletResponse resp, int status, String title, String message) {
        resp.setStatus(status);
        render(req, resp, "error", Map.of(
                "status", status,
                "title", title,
                "message", message
        ));
    }

    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        renderError(req, resp, 500, "Erreur interne", "Une erreur inattendue s'est produite.");
    }
}
