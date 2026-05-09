package fr.esgi.fx.kanban.presentation.shared.middlewares;

import fr.esgi.fx.kanban.application.user.ports.SessionManager;
import fr.esgi.fx.kanban.infrastructure.user.adapters.HttpSessionManager;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebFilter("/*")
public class AuthMiddleware implements Filter {

    private static final List<String> PUBLIC_ROUTES = List.of(
        "/auth", "/api/auth/login", "/api/auth/register"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        boolean isPublic = PUBLIC_ROUTES.stream()
                .anyMatch(path::startsWith);

        if (isPublic) {
            chain.doFilter(req, resp);
            return;
        }

        SessionManager sessionService = new HttpSessionManager(
                request.getSession(false)
        );

        if (sessionService.getCurrentUser().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/auth");
            return;
        }

        chain.doFilter(req, resp);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }
}
