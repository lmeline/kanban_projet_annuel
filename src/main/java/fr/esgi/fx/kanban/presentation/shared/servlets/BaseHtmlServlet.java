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

/**
 * Base class for servlets rendering HTML content using the Thymeleaf engine.
 * Handles the boilerplate code for template processing and standard error pages.
 */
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

    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        redirectBack(req, resp);
    }
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws Exception {}

    /**
     * Renders a Thymeleaf template with a provided data model.
     * 
     * @param req      Current request.
     * @param resp     Current response.
     * @param template Template name (relative to configured prefix).
     * @param model    Data to be made available in the template.
     */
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

    /**
     * Renders a template without additional model data.
     */
    protected void render(HttpServletRequest req, HttpServletResponse resp, String template) {
        render(req, resp, template, Map.of());
    }

    /**
     * Renders a standardized error page.
     * 
     * @param req     Current request.
     * @param resp    Current response.
     * @param status  HTTP status code.
     * @param title   Error title for the user.
     * @param message Detailed error message.
     */
    protected void renderError(HttpServletRequest req, HttpServletResponse resp, int status, String title, String message) {
        resp.setStatus(status);
        render(req, resp, "error", Map.of(
                "status", status,
                "title", title,
                "message", message
        ));
    }

    /**
     * Default exception handler for HTML servlets.
     * Displays a generic 500 error page.
     */
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        renderError(req, resp, 500, "Erreur interne", "Une erreur inattendue s'est produite.");
    }

    /**
     * Simplified redirect helper.
     */
    protected void redirect(HttpServletResponse resp, String url) {
        try {
            resp.sendRedirect(url);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Simplified redirect helper to the previous page
     */
    protected void redirectBack(HttpServletRequest req, HttpServletResponse resp) {
        String referer = req.getHeader("Referer");
        redirect(resp, referer != null ? referer : "/");
    }
}
