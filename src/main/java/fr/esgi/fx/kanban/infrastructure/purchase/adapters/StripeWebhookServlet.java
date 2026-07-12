package fr.esgi.fx.kanban.infrastructure.purchase.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import fr.esgi.fx.kanban.application.purchase.commands.ConfirmBoardPurchaseCommand;
import fr.esgi.fx.kanban.application.purchase.commands.ConfirmBoardPurchaseCommandHandler;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.infrastructure.purchase.config.StripeConfig;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.stream.Collectors;

/**
 * Inbound Stripe webhook adapter. As an infrastructure adapter it speaks Stripe
 * directly: it verifies the signature, extracts our purchase reference from the
 * session's {@code client_reference_id}, and triggers the payment confirmation.
 *
 * <p>It extends the plain Jakarta {@link HttpServlet} on purpose — no presentation
 * base class is imported, so the presentation layer does not leak into infrastructure.
 * The container discovers it by its {@code @WebServlet} annotation regardless of package.</p>
 *
 * <p>The purchase reference is read straight from the raw JSON rather than the SDK's
 * typed object: the typed deserializer returns empty when the account's API version
 * drifts from the SDK's pinned one, which would otherwise silently drop a paid event.</p>
 */
@WebServlet(name = "StripeWebhookServlet", value = "/api/payments/webhook")
public class StripeWebhookServlet extends HttpServlet {

    private static final String CHECKOUT_SESSION_COMPLETED = "checkout.session.completed";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private String webhookSecret;
    private ConfirmBoardPurchaseCommandHandler confirmBoardPurchaseCommandHandler;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.webhookSecret = StripeConfig.fromProperties().webhookSecret();
        this.confirmBoardPurchaseCommandHandler = (ConfirmBoardPurchaseCommandHandler)
                getServletContext().getAttribute(ConfirmBoardPurchaseCommandHandler.class.getSimpleName());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rawBody = req.getReader().lines().collect(Collectors.joining("\n"));
        String signature = req.getHeader("Stripe-Signature");

        try {
            Event event = Webhook.constructEvent(rawBody, signature, webhookSecret);

            if (!CHECKOUT_SESSION_COMPLETED.equals(event.getType())) {
                resp.setStatus(HttpServletResponse.SC_OK);
                return;
            }

            JsonNode reference = MAPPER.readTree(rawBody)
                    .path("data").path("object").path("client_reference_id");
            if (reference.isMissingNode() || reference.isNull()) {
                throw new IllegalStateException("checkout.session.completed sans client_reference_id");
            }

            confirmBoardPurchaseCommandHandler.handle(new ConfirmBoardPurchaseCommand(
                    PurchaseId.fromString(reference.asText())));

            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (SignatureVerificationException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Signature invalide");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Webhook non traité");
        }
    }
}
