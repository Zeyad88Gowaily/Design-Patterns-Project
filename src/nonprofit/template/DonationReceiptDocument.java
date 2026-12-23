package nonprofit.template;

import nonprofit.model.Donation;

// Template subclass building a single donation receipt.
public class DonationReceiptDocument extends DocumentTemplate {
    private final Donation donation;

    public DonationReceiptDocument(Donation donation) {
        this.donation = donation;
    }

    @Override
    protected String buildBody() {
        StringBuilder body = new StringBuilder();
        body.append("Receipt for: ").append(donation.getDonor().getName()).append("\n");
        body.append("Type: ").append(donation.getType()).append("\n");
        body.append("Date: ").append(donation.getDate());
        String addOns = donation.getDecoratorDescription();
        if (addOns != null && !addOns.isEmpty()) {
            body.append("\nAdd-ons: ").append(addOns);
        }
        String paymentRef = donation.getPaymentReference();
        if (paymentRef != null && !paymentRef.isEmpty()) {
            body.append("\nPayment Ref: ").append(paymentRef);
        }
        return body.toString();
    }

    @Override
    protected String buildSummary() {
        return "Total Amount: $" + String.format("%.2f", donation.getAmount());
    }
}
