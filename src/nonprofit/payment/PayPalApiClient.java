package nonprofit.payment;

import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

// Offline stand-in mimicking PayPal's nested JSON Orders API.
public class PayPalApiClient {
    public JsonObject createOrder(String total, String currency) {
        JsonObject capture = new JsonObject();
        capture.addProperty("id", "CAP-" + shortId());
        capture.addProperty("status", "COMPLETED");

        JsonArray captures = new JsonArray();
        captures.add(capture);
        JsonObject payments = new JsonObject();
        payments.add("captures", captures);
        JsonObject unit = new JsonObject();
        unit.add("payments", payments);
        JsonArray units = new JsonArray();
        units.add(unit);

        JsonObject amount = new JsonObject();
        amount.addProperty("currency_code", currency);
        amount.addProperty("value", total);

        JsonObject order = new JsonObject();
        order.addProperty("id", "ORD-" + shortId());
        order.addProperty("status", "COMPLETED");
        order.add("amount", amount);
        order.add("purchase_units", units);
        return order;
    }

    public JsonObject refundCapture(String captureId) {
        JsonObject response = new JsonObject();
        response.addProperty("id", "REF-" + shortId());
        if (captureId != null && captureId.startsWith("CAP-")) {
            response.addProperty("status", "COMPLETED");
        } else {
            response.addProperty("status", "FAILED");
        }
        return response;
    }

    private static String shortId() {
        String raw = UUID.randomUUID().toString().replace("-", "");
        return raw.substring(0, 12).toUpperCase();
    }
}
