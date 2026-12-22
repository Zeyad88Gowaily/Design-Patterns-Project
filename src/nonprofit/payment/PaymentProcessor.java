package nonprofit.payment;

import nonprofit.model.Donor;

public interface PaymentProcessor {
    String charge(Donor donor, double amount);

    boolean refund(String transactionId);
}
