package fr.esgi.fx.kanban.presentation.shared.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;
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
    }
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws Exception {}

    /**
     * Renders a Thymeleaf template with a provided data model.
     * The current CSRF token is exposed to every template under the {@code csrf} variable
     * so it can be embedded in forms (hidden input) and meta tags.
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

            context.setVariable("csrf", sessionStore(req).csrfToken());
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
     * Sends an error to the container to be handled by web.xml configuration.
     */
    protected void sendError(HttpServletResponse resp, Status status, String message) {
        try {
            if (message != null) {
                resp.sendError(status.getStatusCode(), message);
            } else {
                resp.sendError(status.getStatusCode());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void sendError(HttpServletResponse resp, Status status) {
        sendError(resp, status, null);
    }

    /**
     * Default exception handler for HTML servlets.
     * Delegates the error rendering to the container.
     */
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        sendError(resp, Status.INTERNAL_SERVER_ERROR);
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
