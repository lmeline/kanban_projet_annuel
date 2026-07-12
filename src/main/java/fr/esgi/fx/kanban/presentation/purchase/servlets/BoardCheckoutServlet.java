package fr.esgi.fx.kanban.presentation.purchase.servlets;

import fr.esgi.fx.kanban.application.purchase.commands.InitiateBoardPurchaseCommandHandler;
import fr.esgi.fx.kanban.application.purchase.ports.CheckoutGateway;
import fr.esgi.fx.kanban.presentation.purchase.requests.BoardCheckoutRequest;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response.Status;

import java.util.Map;

@WebServlet(name = "BoardCheckoutServlet", value = "/api/payments/board-checkout")
public class BoardCheckoutServlet extends BaseApiServlet {

    private InitiateBoardPurchaseCommandHandler handler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        handler = (InitiateBoardPurchaseCommandHandler)
                getServletContext().getAttribute(InitiateBoardPurchaseCommandHandler.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        BoardCheckoutRequest request = parseBody(req, BoardCheckoutRequest.class);

        var errors = request.validate();
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        String checkoutUrl = handler.handle(request.toCommand(getConnectedUser(req).id()));

        sendSuccess(resp, Status.OK, Map.of("checkoutUrl", checkoutUrl));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case CheckoutGateway.Failure ex -> sendError(resp, Status.BAD_GATEWAY, "Échec du fournisseur de paiement");
            default -> super.handleException(resp, e);
        }
    }
}
