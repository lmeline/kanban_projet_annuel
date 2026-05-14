package fr.esgi.fx.kanban.presentation.shared.middlewares;

import fr.esgi.fx.kanban.application.user.readmodels.UserSummary;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

@WebFilter("/*")
public class AuthMiddleware extends BaseMiddleware {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        if (isPublicRoute(request)) {
            chain.doFilter(req, resp);
            return;
        }

        Optional<UserSummary> user = sessionManager(request).current();

        if (user.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/auth");
            return;
        }

        request.setAttribute("connectedUser", user.get());
        chain.doFilter(req, resp);
    }
}
