package fr.esgi.fx.kanban.presentation.shared.servlets;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Base Servlet providing common utilities for session management, security, and navigation.
 */
public abstract class BaseServlet extends HttpServlet {

    /**
     * Key used to store the user summary in the Request scope (after authentication filter).
     */
    public static final String CONNECTED_USER_ATTR = "connectedUser";

    /**
     * Returns a session store instance for the current request.
     * Encapsulates the choice of implementation (currently HttpSession).
     */
    protected SessionStore sessionStore(HttpServletRequest request) {
        return new HttpSessionStore(request);
    }

    /**
     * Retrieves the user injected by the AuthMiddleware from the request attributes.
     * Preferred over direct session access for consistent security checks.
     */
    protected UserSummary getConnectedUser(HttpServletRequest request) {
        return (UserSummary) request.getAttribute(CONNECTED_USER_ATTR);
    }

    /**
     * Reads an optional Integer query parameter. Returns null if absent or blank.
     *
     * @throws RequestValidationException if present but non-numeric.
     */
    protected Integer queryInt(HttpServletRequest req, String name) {
        String raw = req.getParameter(name);
        if (raw == null || raw.isBlank()) return null;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new RequestValidationException("Paramètre `" + name + "` invalide");
        }
    }

    /**
     * Reads a Long path parameter at the given segment index.
     *
     * @throws RequestValidationException if missing or non-numeric.
     */
    protected Long pathLong(HttpServletRequest req, int index) {
        String[] parts = pathParts(req);
        if (index >= parts.length || parts[index].isBlank()) {
            throw new RequestValidationException("Paramètre de chemin manquant");
        }
        try {
            return Long.parseLong(parts[index]);
        } catch (NumberFormatException e) {
            throw new RequestValidationException("Paramètre de chemin invalide : " + parts[index]);
        }
    }

    /**
     * Reads a raw String path parameter at the given segment index.
     *
     * @throws RequestValidationException if missing or blank.
     */
    protected String pathString(HttpServletRequest req, int index) {
        String[] parts = pathParts(req);
        if (index >= parts.length || parts[index].isBlank()) {
            throw new RequestValidationException("Paramètre de chemin manquant");
        }
        return parts[index];
    }

    /**
     * Splits pathInfo into segments. Returns an empty array if null or "/".
     */
    protected String[] pathParts(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) return new String[0];
        return pathInfo.substring(1).split("/");
    }
}
