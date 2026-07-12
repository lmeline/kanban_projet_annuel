package fr.esgi.fx.kanban.presentation.shared.middlewares;

import java.util.List;

import fr.esgi.fx.kanban.presentation.shared.services.SessionStore;
import fr.esgi.fx.kanban.presentation.shared.services.impl.HttpSessionStore;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;

public abstract class BaseMiddleware implements Filter {
    protected static final List<String> PUBLIC_ROUTES = List.of(
            "/auth", "/api/auth/login", "/api/auth/register",
            // Stripe webhook: server-to-server, no session nor CSRF token.
            "/api/payments/webhook"
    );

    protected SessionStore sessionStore(HttpServletRequest request) {
        return new HttpSessionStore(request);
    }

    protected boolean isPublicRoute(HttpServletRequest request) {
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        if (path.startsWith("/static/")) {
            return true;
        }

        return PUBLIC_ROUTES.stream().anyMatch(path::equals);
    }
}
