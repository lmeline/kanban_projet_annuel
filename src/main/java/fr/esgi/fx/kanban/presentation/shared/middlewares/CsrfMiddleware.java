package fr.esgi.fx.kanban.presentation.shared.middlewares;

import fr.esgi.fx.kanban.presentation.shared.services.CsrfTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/**
 * Filter that verifies a valid CSRF token on every state-changing request.
 * Safe HTTP methods and public routes (login/register) are bypassed.
 * The token must be provided in either the X-CSRF-Token header or the _csrf form parameter,
 * and must match the token stored in the user session.
 */
public class CsrfMiddleware extends BaseMiddleware {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final String HEADER_NAME = "X-CSRF-Token";
    private static final String PARAM_NAME  = "_csrf";

    private final CsrfTokenService csrfTokenService = new CsrfTokenService();

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        if (SAFE_METHODS.contains(request.getMethod()) || isPublicRoute(request)) {
            chain.doFilter(req, resp);
            return;
        }

        String received = extractToken(request);
        String expected = sessionStore(request).csrfToken();

        if (!csrfTokenService.matches(received, expected)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Jeton CSRF invalide");
            return;
        }

        chain.doFilter(req, resp);
    }

    /**
     * Reads the token from the header first, then falls back to the form parameter.
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER_NAME);
        if (header != null && !header.isBlank()) return header;
        return request.getParameter(PARAM_NAME);
    }
}
