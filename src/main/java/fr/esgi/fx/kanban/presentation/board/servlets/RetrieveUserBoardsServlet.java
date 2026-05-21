package fr.esgi.fx.kanban.presentation.board.servlets;

import fr.esgi.fx.kanban.application.board.queries.RetrieveUserBoardsQueryHandler;
import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;
import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.presentation.board.requests.RetrieveUserBoardsRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "RetrieveUserBoardsServlet", value = "/api/user-boards")
public class RetrieveUserBoardsServlet extends BaseApiServlet {

    private RetrieveUserBoardsQueryHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (RetrieveUserBoardsQueryHandler)
                getServletContext().getAttribute(RetrieveUserBoardsQueryHandler.class.getSimpleName());
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        RetrieveUserBoardsRequest request = new RetrieveUserBoardsRequest(
                queryInt(req, "page"),
                queryInt(req, "size")
        );

        Paginator<BoardSummary> result = handler.handle(request.toQuery(getConnectedUser(req).id()));

        sendJson(resp, result);
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case QueryParameterException ex -> sendError(resp, 400, ex.getMessage());
            case RequestValidationException ex -> super.handleException(resp, ex);
            default -> super.handleException(resp, e);
        }
    }
}
