package fr.esgi.fx.kanban.presentation.shared.middlewares;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Filter that redirects already-authenticated users away from public routes (login/register).
 * Mapping and filter order are declared in web.xml.
 */
public class GuestMiddleware extends BaseMiddleware {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        if (!isPublicRoute(request)) {
            chain.doFilter(req, resp);
            return;
        }

        if (sessionStore(request).current().isPresent()) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        chain.doFilter(request, response);
    }
}
