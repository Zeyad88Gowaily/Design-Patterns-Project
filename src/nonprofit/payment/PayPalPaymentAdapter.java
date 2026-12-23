package nonprofit.payment;

import java.util.Locale;

import com.google.gson.JsonObject;

import nonprofit.model.Donor;

// Adapter translating PaymentProcessor calls to PayPalApiClient.
public class PayPalPaymentAdapter implements PaymentProcessor {
    private static final String CURRENCY = "USD";

    private final PayPalApiClient client;

    public PayPalPaymentAdapter() {
        this(new PayPalApiClient());
    }

    public PayPalPaymentAdapter(PayPalApiClient client) {
        if (client == null) {
            throw new IllegalArgumentException("A PayPal client is required.");
        }
        this.client = client;
    }

    @Override
    // Format amount as a decimal string and read the nested capture ID.
    public String charge(Donor donor, double amount) {
        String total = String.format(Locale.ROOT, "%.2f", amount);
        JsonObject order = client.createOrder(total, CURRENCY);
        if (!"COMPLETED".equals(order.get("status").getAsString())) {
            String donorName;
            if (donor == null) {
                donorName = "donor";
            } else {
                donorName = donor.getName();
            }
            throw new IllegalStateException("PayPal did not accept the payment from " + donorName + ".");
        }
        JsonObject firstUnit = order.getAsJsonArray("purchase_units").get(0).getAsJsonObject();
        JsonObject payments = firstUnit.getAsJsonObject("payments");
        JsonObject firstCapture = payments.getAsJsonArray("captures").get(0).getAsJsonObject();
        return firstCapture.get("id").getAsString();
    }

    @Override
    public boolean refund(String transactionId) {
        JsonObject response = client.refundCapture(transactionId);
        return "COMPLETED".equals(response.get("status").getAsString());
    }
}
