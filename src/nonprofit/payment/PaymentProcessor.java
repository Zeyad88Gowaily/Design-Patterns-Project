package nonprofit.payment;

import nonprofit.model.Donor;

// Adapter target interface for charging and refunding online donations.
public interface PaymentProcessor {
    String charge(Donor donor, double amount);

    boolean refund(String transactionId);
}
