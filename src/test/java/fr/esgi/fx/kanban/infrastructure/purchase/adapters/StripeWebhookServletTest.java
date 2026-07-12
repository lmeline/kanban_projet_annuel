package fr.esgi.fx.kanban.infrastructure.purchase.adapters;

import fr.esgi.fx.kanban.application.purchase.commands.ConfirmBoardPurchaseCommandHandler;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StripeWebhookServlet Unit Tests")
class StripeWebhookServletTest {

    private StripeWebhookServlet servlet;
    private BoardPurchaseRepository repositoryStub;
    private ConfirmBoardPurchaseCommandHandler handler;
    
    private BoardPurchase capturedPurchase;
    private PurchaseId expectedPurchaseId;
    private boolean shouldThrowOnFind;
    
    private String webhookSecret = "whsec_12345"; // matches test resources/application.properties

    @BeforeEach
    void setUp() throws Exception {
        capturedPurchase = null;
        expectedPurchaseId = null;
        shouldThrowOnFind = false;

        repositoryStub = new BoardPurchaseRepository() {
            @Override
            public void insert(BoardPurchase purchase) {}

            @Override
            public Optional<BoardPurchase> findById(PurchaseId id) {
                if (shouldThrowOnFind) {
                    throw new RuntimeException("DB error");
                }
                if (expectedPurchaseId != null && expectedPurchaseId.equals(id)) {
                    return Optional.of(BoardPurchase.start(UserId.generate(), BoardTitle.fromString("Test Board"), Color.fromString("#123456")));
                }
                return Optional.empty();
            }

            @Override
            public void save(BoardPurchase purchase) {
                capturedPurchase = purchase;
            }
        };

        handler = new ConfirmBoardPurchaseCommandHandler(repositoryStub);
        servlet = new StripeWebhookServlet();

        // Build ServletConfig / ServletContext proxies
        ServletContext servletContext = (ServletContext) Proxy.newProxyInstance(
                ServletContext.class.getClassLoader(),
                new Class<?>[]{ServletContext.class},
                (proxy, method, args) -> {
                    if ("getAttribute".equals(method.getName()) && ConfirmBoardPurchaseCommandHandler.class.getSimpleName().equals(args[0])) {
                        return handler;
                    }
                    return null;
                }
        );

        ServletConfig servletConfig = (ServletConfig) Proxy.newProxyInstance(
                ServletConfig.class.getClassLoader(),
                new Class<?>[]{ServletConfig.class},
                (proxy, method, args) -> {
                    if ("getServletContext".equals(method.getName())) {
                        return servletContext;
                    }
                    if ("getServletName".equals(method.getName())) {
                        return "StripeWebhookServlet";
                    }
                    return null;
                }
        );

        servlet.init(servletConfig);
    }

    @Test
    @DisplayName("Should successfully handle checkout.session.completed event and confirm purchase")
    void shouldHandleCheckoutSessionCompleted() throws Exception {
        PurchaseId purchaseId = PurchaseId.generate();
        expectedPurchaseId = purchaseId;

        String rawBody = "{\n" +
                "  \"id\": \"evt_123\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"type\": \"checkout.session.completed\",\n" +
                "  \"data\": {\n" +
                "    \"object\": {\n" +
                "      \"id\": \"cs_test_123\",\n" +
                "      \"client_reference_id\": \"" + purchaseId.toString() + "\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        long timestamp = System.currentTimeMillis() / 1000L;
        String signature = computeStripeSignature(rawBody, webhookSecret, timestamp);

        HttpServletRequest req = createRequestProxy(rawBody, signature);

        final int[] statusHolder = new int[1];
        HttpServletResponse resp = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("setStatus".equals(method.getName())) {
                        statusHolder[0] = (int) args[0];
                    }
                    return null;
                }
        );

        servlet.doPost(req, resp);

        assertEquals(HttpServletResponse.SC_OK, statusHolder[0]);
        assertNotNull(capturedPurchase);
        assertEquals(PurchaseStatus.CONFIRMED, capturedPurchase.status());
    }

    @Test
    @DisplayName("Should return SC_OK and ignore non-checkout.session.completed events")
    void shouldIgnoreOtherEventTypes() throws Exception {
        String rawBody = "{\n" +
                "  \"id\": \"evt_123\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"type\": \"payment_intent.succeeded\"\n" +
                "}";

        long timestamp = System.currentTimeMillis() / 1000L;
        String signature = computeStripeSignature(rawBody, webhookSecret, timestamp);

        HttpServletRequest req = createRequestProxy(rawBody, signature);

        final int[] statusHolder = new int[1];
        HttpServletResponse resp = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("setStatus".equals(method.getName())) {
                        statusHolder[0] = (int) args[0];
                    }
                    return null;
                }
        );

        servlet.doPost(req, resp);

        assertEquals(HttpServletResponse.SC_OK, statusHolder[0]);
        assertNull(capturedPurchase);
    }

    @Test
    @DisplayName("Should return SC_BAD_REQUEST when signature verification fails")
    void shouldReturnBadRequestOnSignatureVerificationFailure() throws Exception {
        String rawBody = "{}";
        String invalidSignature = "t=123,v1=badsignature";

        HttpServletRequest req = createRequestProxy(rawBody, invalidSignature);

        final int[] errorCodeHolder = new int[1];
        HttpServletResponse resp = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) {
                        errorCodeHolder[0] = (int) args[0];
                    }
                    return null;
                }
        );

        servlet.doPost(req, resp);

        assertEquals(HttpServletResponse.SC_BAD_REQUEST, errorCodeHolder[0]);
        assertNull(capturedPurchase);
    }

    @Test
    @DisplayName("Should return SC_INTERNAL_SERVER_ERROR when event processing fails (missing client_reference_id)")
    void shouldReturnInternalServerErrorOnMissingReferenceId() throws Exception {
        String rawBody = "{\n" +
                "  \"id\": \"evt_123\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"type\": \"checkout.session.completed\",\n" +
                "  \"data\": {\n" +
                "    \"object\": {\n" +
                "      \"id\": \"cs_test_123\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        long timestamp = System.currentTimeMillis() / 1000L;
        String signature = computeStripeSignature(rawBody, webhookSecret, timestamp);

        HttpServletRequest req = createRequestProxy(rawBody, signature);

        final int[] errorCodeHolder = new int[1];
        HttpServletResponse resp = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) {
                        errorCodeHolder[0] = (int) args[0];
                    }
                    return null;
                }
        );

        servlet.doPost(req, resp);

        assertEquals(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, errorCodeHolder[0]);
        assertNull(capturedPurchase);
    }

    @Test
    @DisplayName("Should return SC_INTERNAL_SERVER_ERROR when command handler throws an exception")
    void shouldReturnInternalServerErrorOnHandlerException() throws Exception {
        PurchaseId purchaseId = PurchaseId.generate();
        expectedPurchaseId = purchaseId;
        shouldThrowOnFind = true; // force the repository stub to throw an exception

        String rawBody = "{\n" +
                "  \"id\": \"evt_123\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"type\": \"checkout.session.completed\",\n" +
                "  \"data\": {\n" +
                "    \"object\": {\n" +
                "      \"id\": \"cs_test_123\",\n" +
                "      \"client_reference_id\": \"" + purchaseId.toString() + "\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        long timestamp = System.currentTimeMillis() / 1000L;
        String signature = computeStripeSignature(rawBody, webhookSecret, timestamp);

        HttpServletRequest req = createRequestProxy(rawBody, signature);

        final int[] errorCodeHolder = new int[1];
        HttpServletResponse resp = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) {
                        errorCodeHolder[0] = (int) args[0];
                    }
                    return null;
                }
        );

        servlet.doPost(req, resp);

        assertEquals(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, errorCodeHolder[0]);
        assertNull(capturedPurchase);
    }

    private HttpServletRequest createRequestProxy(String rawBody, String signature) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> {
                    if ("getHeader".equals(method.getName()) && "Stripe-Signature".equals(args[0])) {
                        return signature;
                    }
                    if ("getReader".equals(method.getName())) {
                        return new BufferedReader(new StringReader(rawBody));
                    }
                    return null;
                }
        );
    }

    private String computeStripeSignature(String rawBody, String secret, long timestamp) throws Exception {
        String payload = timestamp + "." + rawBody;
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secretKeySpec);
        byte[] hash = sha256_HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));

        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return "t=" + timestamp + ",v1=" + hexString.toString();
    }
}
