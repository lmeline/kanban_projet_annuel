package fr.esgi.fx.kanban.presentation.search.servlets;

import fr.esgi.fx.kanban.application.search.queries.GlobalSearchQuery;
import fr.esgi.fx.kanban.application.search.queries.GlobalSearchQueryHandler;
import fr.esgi.fx.kanban.application.search.readmodels.GlobalSearchResults;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "GlobalSearchServlet", value = "/api/search")
public class GlobalSearchServlet extends BaseApiServlet {

    private GlobalSearchQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (GlobalSearchQueryHandler) getServletContext().getAttribute(GlobalSearchQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String searchTerm = req.getParameter("q");

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            sendJson(resp, new GlobalSearchResults(java.util.List.of(), java.util.List.of()));
            return;
        }

        GlobalSearchResults results = handler.handle(new GlobalSearchQuery(searchTerm.trim()));
        sendJson(resp, results);
    }
}
