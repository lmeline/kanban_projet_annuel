package fr.esgi.fx.kanban.presentation.shared.servlets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class BaseApiServlet extends HttpServlet {
    protected final ObjectMapper objectMapper = new ObjectMapper();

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
        sendJson(resp, Map.of("error", message != null ? message : "Unknown error"));
    }

    protected String[] getPathParts(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) return new String[0];
        return pathInfo.replaceFirst("^/", "").split("/");
    }

    protected Long parseId(String part) {
        return Long.parseLong(part);
    }

    protected <T> T parseBody(HttpServletRequest req, Class<T> c) throws IOException {
        String body = req.getReader().lines().collect(Collectors.joining());
        return objectMapper.readValue(body, c);
    }

    protected void handleException(HttpServletResponse resp, Exception e) {
        switch (e) {
            case JsonProcessingException ex -> sendError(resp, 400, ex.getOriginalMessage());
            case NumberFormatException ex -> sendError(resp, 400, "Identifiant invalide");
            case RuntimeException ex when ex.getMessage() != null -> sendError(resp, 500, ex.getMessage());
            default -> sendError(resp, 500, "Erreur interne");
        }
    }
}
