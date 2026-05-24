package fr.esgi.fx.kanban.presentation.shared.servlets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Base class for servlets providing a JSON REST API.
 * Automates request body parsing, JSON serialization, and standardized error handling.
 */
public abstract class BaseApiServlet extends BaseServlet {

    /**
     * Shared Jackson object mapper for JSON operations.
     * Static + final : thread-safe and instantiated once for all servlet instances.
     */
    protected static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected final void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handleGet(req, resp);
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    @Override
    protected final void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handlePost(req, resp);
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    @Override
    protected final void doPut(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handlePut(req, resp);
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    @Override
    protected final void doPatch(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handlePatch(req, resp);
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    @Override
    protected final void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handleDelete(req, resp);
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendError(resp, 405, "Méthode non supportée");
    }
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendError(resp, 405, "Méthode non supportée");
    }

    protected void handlePut(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendError(resp, 405, "Méthode non supportée");
    }
    protected void handlePatch(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendError(resp, 405, "Méthode non supportée");
    }
    protected void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendError(resp, 405, "Méthode non supportée");
    }

    /**
     * Sends a Java object as a JSON response.
     * 
     * @param resp Current response.
     * @param data Object to serialize.
     */
    protected void sendJson(HttpServletResponse resp, Object data) {
        try {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(resp.getWriter(), data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends a simple JSON error message.
     * 
     * @param resp    Current response.
     * @param status  HTTP status code.
     * @param message Error description.
     */
    protected void sendError(HttpServletResponse resp, int status, String message) {
        resp.setStatus(status);
        sendJson(resp, Map.of("error", message != null ? message : "Erreur interne"));
    }

    /**
     * Sends a JSON response containing multiple field-level validation errors.
     * 
     * @param resp   Current response.
     * @param status HTTP status code (usually 400).
     * @param errors Map of field names to error messages.
     */
    protected void sendErrors(HttpServletResponse resp, int status, Map<String, String> errors) {
        resp.setStatus(status);
        sendJson(resp, Map.of(
                "error", "Erreur de validation",
                "errors", errors
        ));
    }

    /**
     * Sets a success HTTP status code without a body.
     */
    protected void sendSuccess(HttpServletResponse resp, int status) {
        resp.setStatus(status);
    }

    /**
     * Parses the HTTP request body into a Java object of the specified class.
     * 
     * @param req   Current request.
     * @param clazz Target class for deserialization.
     * @param <T>   The target type.
     * @return The parsed object.
     * @throws RequestValidationException if the JSON is malformed.
     */
    protected <T> T parseBody(HttpServletRequest req, Class<T> clazz) {
        try {
            String body = req.getReader().lines().collect(Collectors.joining());
            return objectMapper.readValue(body, clazz);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RequestValidationException("Format de la requête invalide (JSON malformé)");
        }

    }

    /**
     * Helper to split the pathInfo into segments.
     */
    protected String[] getPathParts(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) return new String[0];
        return pathInfo.replaceFirst("^/", "").split("/");
    }

    /**
     * Centralized exception handler for API servlets.
     * Translates RequestValidationException and Jackson errors into 400 responses.
     * 
     * @param resp Current response.
     * @param e    The caught exception.
     */
    protected void handleException(HttpServletResponse resp, Exception e) {
        if (e instanceof RequestValidationException ex) {
            if (ex.hasFieldErrors()) {
                sendErrors(resp, 400, ex.getErrors());
            } else {
                sendError(resp, 400, ex.getMessage());
            }
        } else if (Objects.requireNonNull(e) instanceof JsonProcessingException ex) {
            sendError(resp, 400, ex.getOriginalMessage());
        } else {
            sendError(resp, 500, "Erreur interne");
        }
    }
}
