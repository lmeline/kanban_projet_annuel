package fr.esgi.fx.kanban.presentation.purchase.servlets;

import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Landing after a cancelled checkout: the purchase stays PENDING, no board is
 * created. Sends the user back to the dashboard.
 */
@WebServlet(name = "PaymentCancelServlet", value = "/payments/cancel")
public class PaymentCancelServlet extends BaseHtmlServlet {

    @Override
    public void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        redirect(resp, "/home");
    }
}
