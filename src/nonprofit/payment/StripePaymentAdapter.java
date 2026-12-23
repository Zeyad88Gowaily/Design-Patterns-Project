package nonprofit.payment;

import com.google.gson.JsonObject;

import nonprofit.model.Donor;

// Adapter translating PaymentProcessor calls to StripeApiClient.
public class StripePaymentAdapter implements PaymentProcessor {
    private static final String CURRENCY = "usd";

    private final StripeApiClient client;

    public StripePaymentAdapter() {
        this(new StripeApiClient());
    }

    public StripePaymentAdapter(StripeApiClient client) {
        if (client == null) {
            throw new IllegalArgumentException("A Stripe client is required.");
        }
        this.client = client;
    }

    @Override
    // Convert dollars to cents because Stripe expects smallest currency unit.
    public String charge(Donor donor, double amount) {
        long cents = Math.round(amount * 100);
        JsonObject response = client.createPaymentIntent(cents, CURRENCY);
        if (!"succeeded".equals(response.get("status").getAsString())) {
            String donorName;
            if (donor == null) {
                donorName = "donor";
            } else {
                donorName = donor.getName();
            }
            throw new IllegalStateException("Stripe did not accept the payment from " + donorName + ".");
        }
        return response.get("id").getAsString();
    }

    @Override
    public boolean refund(String transactionId) {
        JsonObject response = client.createRefund(transactionId);
        return "succeeded".equals(response.get("status").getAsString());
    }
}
