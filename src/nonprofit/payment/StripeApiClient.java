package nonprofit.payment;

import java.util.UUID;

import com.google.gson.JsonObject;

public class StripeApiClient {
    public JsonObject createPaymentIntent(long cents, String currency) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Stripe amount must be positive.");
        }
        JsonObject response = new JsonObject();
        response.addProperty("id", "pi_" + shortId());
        response.addProperty("object", "payment_intent");
        response.addProperty("amount", cents);
        response.addProperty("currency", currency);
        response.addProperty("status", "succeeded");
        return response;
    }

    public JsonObject createRefund(String intentId) {
        JsonObject response = new JsonObject();
        response.addProperty("id", "re_" + shortId());
        response.addProperty("object", "refund");
        response.addProperty("payment_intent", intentId);
        if (intentId != null && intentId.startsWith("pi_")) {
            response.addProperty("status", "succeeded");
        } else {
            response.addProperty("status", "failed");
        }
        return response;
    }

    private static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 14);
    }
}
