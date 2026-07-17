package fr.esgi.fx.kanban.presentation.shared.middlewares;

import java.util.List;

import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;

public abstract class BaseMiddleware implements Filter {
    protected static final List<String> PUBLIC_ROUTES = List.of(
            "/auth", "/forgot-password", "/api/auth/login", "/api/auth/register",
            // Stripe webhook: server-to-server, no session nor CSRF token.
            "/api/payments/webhook"
    );

    protected SessionStore sessionStore(HttpServletRequest request) {
        return new HttpSessionStore(request);
    }

    protected boolean isStaticResource(HttpServletRequest request) {
        return path(request).startsWith("/static/");
    }

    protected boolean isGuestRoute(HttpServletRequest request) {
        return PUBLIC_ROUTES.contains(path(request));
    }

    protected boolean isPublicRoute(HttpServletRequest request) {
        return isStaticResource(request) || isGuestRoute(request);
    }

    private String path(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }
}
