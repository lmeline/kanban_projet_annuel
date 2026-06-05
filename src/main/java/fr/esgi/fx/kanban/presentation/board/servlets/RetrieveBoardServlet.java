package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.queries.RetrieveBoardQuery;
import fr.esgi.fx.kanban.application.board.queries.RetrieveBoardQueryHandler;
import fr.esgi.fx.kanban.application.board.readmodels.BoardReadModel;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

/**
 * Renders the kanban board detail page for {@code GET /boards/{id}}.
 * The board id is read from the path; any path issue or missing board is
 * translated to a 404.
 */
@WebServlet(name = "RetrieveBoardServlet", value = "/boards/*")
public class RetrieveBoardServlet extends BaseHtmlServlet {

    private RetrieveBoardQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveBoardQueryHandler)
                getServletContext().getAttribute(RetrieveBoardQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        BoardReadModel board = handler.handle(new RetrieveBoardQuery(
                BoardId.fromString(pathString(req, 0))
        ));

        render(req, resp, "board", Map.of("board", board));
    }

    @Override
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e) {
        switch (e) {
            case RequestValidationException ignored -> sendError(resp, Status.NOT_FOUND);
            case IdentifierException ignored        -> sendError(resp, Status.NOT_FOUND);
            case BoardException.NotFound ignored    -> sendError(resp, Status.NOT_FOUND);
            default -> super.handleException(req, resp, e);
        }
    }
}
