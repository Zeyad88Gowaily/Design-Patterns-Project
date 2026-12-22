package nonprofit.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;

import nonprofit.model.Donor;

class PaymentAdapterTest {
    private final Donor donor = new Donor("Amina", "amina@example.org", "555-0100", "email");

    @Test
    void stripeAdapterConvertsToCentsAndReturnsIntentId() {
        final long[] seenCents = new long[1];
        StripeApiClient spy = new StripeApiClient() {
            @Override
            public JsonObject createPaymentIntent(long cents, String currency) {
                seenCents[0] = cents;
                return super.createPaymentIntent(cents, currency);
            }
        };
        String transactionId = new StripePaymentAdapter(spy).charge(donor, 12.34);

        assertEquals(1234, seenCents[0]);
        assertTrue(transactionId.startsWith("pi_"));
    }

    @Test
    void paypalAdapterFormatsAmountAndReturnsCaptureId() {
        final String[] seenTotal = new String[1];
        PayPalApiClient spy = new PayPalApiClient() {
            @Override
            public JsonObject createOrder(String total, String currency) {
                seenTotal[0] = total;
                return super.createOrder(total, currency);
            }
        };
        String transactionId = new PayPalPaymentAdapter(spy).charge(donor, 5);

        assertEquals("5.00", seenTotal[0]);
        assertTrue(transactionId.startsWith("CAP-"));
    }

    @Test
    void bothAdaptersAreInterchangeableAsPaymentProcessors() {
        PaymentProcessor[] processors = {new StripePaymentAdapter(), new PayPalPaymentAdapter()};
        for (PaymentProcessor processor : processors) {
            String transactionId = processor.charge(donor, 20);
            assertTrue(processor.refund(transactionId));
            assertFalse(processor.refund("not-a-transaction"));
        }
    }
}
