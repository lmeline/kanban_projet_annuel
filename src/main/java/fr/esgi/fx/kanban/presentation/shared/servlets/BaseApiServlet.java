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

public abstract class BaseApiServlet extends BaseServlet {

    protected final ObjectMapper objectMapper = new ObjectMapper();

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

    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handlePut(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handlePatch(HttpServletRequest req, HttpServletResponse resp) throws Exception {}
    protected void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws Exception {}

    protected void sendJson(HttpServletResponse resp, Object data) {
        try {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(resp.getWriter(), data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void sendError(HttpServletResponse resp, int status, String message) {
        resp.setStatus(status);
        sendJson(resp, Map.of("error", message != null ? message : "Erreur interne"));
    }

    protected void sendErrors(HttpServletResponse resp, int status, Map<String, String> errors) {
        resp.setStatus(status);
        sendJson(resp, Map.of(
                "error", "Erreur de validation",
                "errors", errors
        ));
    }

    protected void sendSuccess(HttpServletResponse resp, int status) {
        resp.setStatus(status);
    }

    protected <T> T parseBody(HttpServletRequest req, Class<T> clazz) {
        try {
            String body = req.getReader().lines().collect(Collectors.joining());
            return objectMapper.readValue(body, clazz);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RequestValidationException("Format de la requête invalide (JSON malformé)");
        }

    }

    protected String[] getPathParts(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) return new String[0];
        return pathInfo.replaceFirst("^/", "").split("/");
    }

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
