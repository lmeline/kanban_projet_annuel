package fr.esgi.fx.kanban.presentation.shared.middlewares;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseServlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * Filter checking for authentication on all non-public routes.
 * Populates the request attribute 'connectedUser' for use in downstream servlets and templates.
 */
@WebFilter("/*")
public class AuthMiddleware extends BaseMiddleware {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        if (req.getDispatcherType() == DispatcherType.ERROR) {
            chain.doFilter(req, resp);
            return;
        }
        
        if (isPublicRoute(request)) {
            chain.doFilter(req, resp);
            return;
        }

        Optional<UserSummary> user = sessionStore(request).current();

        if (user.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/auth");
            return;
        }

        request.setAttribute(BaseServlet.CONNECTED_USER_ATTR, user.get());
        chain.doFilter(req, resp);
    }
}
