package nonprofit.payment;

import java.util.Locale;

import com.google.gson.JsonObject;

import nonprofit.model.Donor;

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
        return order.getAsJsonArray("purchase_units").get(0).getAsJsonObject()
                .getAsJsonObject("payments").getAsJsonArray("captures").get(0).getAsJsonObject()
                .get("id").getAsString();
    }

    @Override
    public boolean refund(String transactionId) {
        return "COMPLETED".equals(client.refundCapture(transactionId).get("status").getAsString());
    }
}
