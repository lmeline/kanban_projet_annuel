package fr.esgi.fx.kanban.presentation.shared.middlewares;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * Filter responsible for enforcing authentication on protected routes.
 * Redirects unauthenticated users to the login page and injects the connected user into the request attributes.
 */
@WebFilter("/*")
public class AuthMiddleware extends BaseMiddleware {

    /**
     * Intercepts requests to check for a valid session.
     * 
     * @param req   The incoming request.
     * @param resp  The outgoing response.
     * @param chain The filter chain.
     */
    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        
        // Skip check for public routes (e.g., login, register, static assets)
        if (isPublicRoute(request)) {
            chain.doFilter(req, resp);
            return;
        }

        Optional<UserSummary> user = sessionManager(request).current();

        if (user.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/auth");
            return;
        }

        // Make the user data available to servlets and templates
        request.setAttribute("connectedUser", user.get());
        chain.doFilter(req, resp);
    }
}
