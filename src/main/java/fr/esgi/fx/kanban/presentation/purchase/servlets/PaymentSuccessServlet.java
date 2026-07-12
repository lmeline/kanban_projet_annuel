package fr.esgi.fx.kanban.presentation.purchase.servlets;

import fr.esgi.fx.kanban.presentation.shared.servlets.BaseHtmlServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Landing page after a successful checkout. The board is created asynchronously
 * from the payment confirmation; this page reassures the user and sends them back
 * to the dashboard, where the board appears once ready.
 */
@WebServlet(name = "PaymentSuccessServlet", value = "/payments/success")
public class PaymentSuccessServlet extends BaseHtmlServlet {

    @Override
    public void handleGet(HttpServletRequest req, HttpServletResponse resp) {
        render(req, resp, "payment-success");
    }
}
